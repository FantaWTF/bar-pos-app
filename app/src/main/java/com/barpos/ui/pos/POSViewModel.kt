package com.barpos.ui.pos

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.barpos.BarApplication
import com.barpos.data.database.entity.*
import com.barpos.data.repository.MemberRepository
import com.barpos.data.repository.ProductRepository
import com.barpos.data.repository.SalesRepository
import com.barpos.data.repository.SettingsRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

/** Shown on the confirmation card right after a sale, until it is dismissed or undone. */
data class SaleReceipt(
    val transactionId: Long,
    val memberId: Long,
    val memberName: String,
    val items: List<CartItem>,
    val total: Double,
    val newBalance: Double
)

class POSViewModel(
    memberRepository: MemberRepository,
    productRepository: ProductRepository,
    private val salesRepository: SalesRepository,
    settingsRepository: SettingsRepository
) : ViewModel() {

    val members = memberRepository.activeMembers.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    val categories = productRepository.allCategories.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    val products = productRepository.activeProducts.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    val settings = settingsRepository.settings.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), null
    )

    private val _memberQuery = MutableStateFlow("")
    val memberQuery: StateFlow<String> = _memberQuery.asStateFlow()

    val filteredMembers: StateFlow<List<Member>> = combine(members, _memberQuery) { all, query ->
        val q = query.trim()
        if (q.isEmpty()) all else all.filter { it.name.contains(q, ignoreCase = true) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _selectedMemberId = MutableStateFlow<Long?>(null)

    /** Always the live row from the database, so the balance updates after a payment. */
    val selectedMember: StateFlow<Member?> = combine(members, _selectedMemberId) { all, id ->
        id?.let { wanted -> all.firstOrNull { it.id == wanted } }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    private val _cartItems = MutableStateFlow<List<CartItem>>(emptyList())
    val cartItems: StateFlow<List<CartItem>> = _cartItems.asStateFlow()

    val cartQuantities: StateFlow<Map<Long, Int>> = _cartItems.map { items ->
        items.associate { it.product.id to it.quantity }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    private val _selectedCategoryId = MutableStateFlow<Long?>(null)
    val selectedCategoryId: StateFlow<Long?> = _selectedCategoryId.asStateFlow()

    private val _receipt = MutableStateFlow<SaleReceipt?>(null)
    val receipt: StateFlow<SaleReceipt?> = _receipt.asStateFlow()

    val cartTotal: StateFlow<Double> = _cartItems.map { items ->
        items.sumOf { it.totalPrice }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    /** "Alle" lists the products grouped in the categories' own order, then by name. */
    val filteredProducts: StateFlow<List<Product>> = combine(
        products, categories, _selectedCategoryId
    ) { allProducts, cats, categoryId ->
        if (categoryId == null) {
            val order = cats.withIndex().associate { (i, c) -> c.id to i }
            allProducts.sortedWith(compareBy({ order[it.categoryId] ?: Int.MAX_VALUE }, { it.name.lowercase() }))
        } else {
            allProducts.filter { it.categoryId == categoryId }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private var saving = false

    fun setMemberQuery(query: String) {
        _memberQuery.value = query
    }

    fun selectMember(member: Member?) {
        _selectedMemberId.value = member?.id
        _memberQuery.value = ""
    }

    /** Kept for callers that resume the screen; the selected member is now always live. */
    fun refreshSelectedMember() = Unit

    fun selectCategory(categoryId: Long?) {
        _selectedCategoryId.value = categoryId
    }

    fun addToCart(product: Product) {
        val current = _cartItems.value.toMutableList()
        val existingIndex = current.indexOfFirst { it.product.id == product.id }
        if (existingIndex >= 0) {
            current[existingIndex] = current[existingIndex].copy(
                quantity = current[existingIndex].quantity + 1
            )
        } else {
            current.add(CartItem(product))
        }
        _cartItems.value = current
    }

    fun removeFromCart(productId: Long) {
        _cartItems.value = _cartItems.value.filter { it.product.id != productId }
    }

    fun incrementQuantity(productId: Long) {
        _cartItems.value = _cartItems.value.map {
            if (it.product.id == productId) it.copy(quantity = it.quantity + 1) else it
        }
    }

    fun decrementQuantity(productId: Long) {
        _cartItems.value = _cartItems.value.mapNotNull {
            if (it.product.id == productId) {
                if (it.quantity > 1) it.copy(quantity = it.quantity - 1) else null
            } else it
        }
    }

    fun clearCart() {
        _cartItems.value = emptyList()
    }

    /** Puts the cart on the selected member's tab ("Skriv på"). */
    fun addToAccount(onSuccess: () -> Unit = {}) {
        val member = selectedMember.value ?: return
        val items = _cartItems.value
        if (items.isEmpty() || saving) return
        saving = true

        val total = items.sumOf { it.totalPrice }
        viewModelScope.launch {
            try {
                val transactionItems = items.map { cartItem ->
                    TransactionItem(
                        productId = cartItem.product.id,
                        productName = cartItem.product.name,
                        quantity = cartItem.quantity,
                        unitPrice = cartItem.product.price
                    )
                }
                val transactionId = salesRepository.recordPurchase(member.id, transactionItems)
                _receipt.value = SaleReceipt(
                    transactionId = transactionId,
                    memberId = member.id,
                    memberName = member.name,
                    items = items,
                    total = total,
                    newBalance = member.balance - total
                )
                clearCart()
                onSuccess()
            } finally {
                saving = false
            }
        }
    }

    /** "Fortryd": reverses the sale and puts the same items back in the cart. */
    fun undoLastSale() {
        val receipt = _receipt.value ?: return
        viewModelScope.launch {
            salesRepository.undoPurchase(receipt.transactionId, receipt.memberId, receipt.total)
            _cartItems.value = receipt.items
            _selectedMemberId.value = receipt.memberId
            _receipt.value = null
        }
    }

    /** Closing the confirmation readies the till for the next person. */
    fun dismissReceipt() {
        if (_receipt.value == null) return
        _receipt.value = null
        _selectedMemberId.value = null
    }

    class Factory(private val application: BarApplication) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return POSViewModel(
                application.memberRepository,
                application.productRepository,
                application.salesRepository,
                application.settingsRepository
            ) as T
        }
    }
}
