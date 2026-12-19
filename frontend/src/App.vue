<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Search, Plus, User, ShoppingBag, Setting,
  Picture, Check, Close, Clock, Box, Star, StarFilled, ChatDotRound
} from '@element-plus/icons-vue'
import {
  FILE_BASE_URL, getItems, createItem, getCategories,
  loginUser, registerUser, uploadImage,
  placeOrder, getBuyerOrders, getSellerOrders, updateOrderStatus,
  getPendingItems, reviewItem,
  getFavoriteIds, getUserFavorites, toggleFavorite,
  getComments, addComment, getSellerItems, unpublishItem
} from './api'

// State
const activeTab = ref('market') // market, hub, admin
const items = ref([])
const categories = ref([])
const pendingItems = ref([])
const buyerOrders = ref([])
const sellerOrders = ref([])
const myListings = ref([])
const favoriteItems = ref([])
const favoriteIds = ref([])

const searchQuery = ref('')
const selectedCategory = ref(null)
const currentUser = ref(JSON.parse(localStorage.getItem('campus_user') || 'null'))

// Modals
const authVisible = ref(false)
const authMode = ref('login') // login | register
const publishVisible = ref(false)
const orderVisible = ref(false)
const detailVisible = ref(false)
const selectedItem = ref(null)

// Comments
const comments = ref([])
const newComment = ref('')

// Forms
const authForm = ref({ username: '', password: '', nickname: '', contactInfo: '' })
const itemForm = ref({ title: '', description: '', price: '', categoryId: null, itemCondition: 'GOOD', imageUrls: '' })
const orderForm = ref({ meetupNote: '' })
const uploading = ref(false)

// Load data
const loadData = async () => {
  try {
    const [itemsRes, catsRes] = await Promise.all([getItems(), getCategories()])
    items.value = itemsRes.data
    categories.value = catsRes.data
  } catch (err) {
    ElMessage.error('Failed to load data: is the backend running on port 8080?')
  }
}

const loadUserData = async () => {
  if (!currentUser.value) {
    favoriteIds.value = []
    return
  }
  try {
    const [bRes, sRes, lRes, fRes, fIdRes] = await Promise.all([
      getBuyerOrders(currentUser.value.id),
      getSellerOrders(currentUser.value.id),
      getSellerItems(currentUser.value.id),
      getUserFavorites(currentUser.value.id),
      getFavoriteIds(currentUser.value.id)
    ])
    buyerOrders.value = bRes.data
    sellerOrders.value = sRes.data
    myListings.value = lRes.data
    favoriteItems.value = fRes.data
    favoriteIds.value = fIdRes.data
  } catch (err) {
    ElMessage.error('Failed to load personal data')
  }
}

const loadPending = async () => {
  if (!currentUser.value || currentUser.value.role !== 'ADMIN') return
  try {
    const res = await getPendingItems(currentUser.value.id)
    pendingItems.value = res.data
  } catch (err) {
    ElMessage.error('Failed to load pending items')
  }
}

onMounted(() => {
  loadData()
  if (currentUser.value) {
    loadUserData()
    if (currentUser.value.role === 'ADMIN') loadPending()
  }
})

// Filtered items
const filteredItems = computed(() => {
  return items.value.filter(item => {
    const matchCat = !selectedCategory.value || item.categoryId === selectedCategory.value
    const q = searchQuery.value.trim().toLowerCase()
    const matchQuery = !q ||
      item.title.toLowerCase().includes(q) ||
      item.description.toLowerCase().includes(q)
    return matchCat && matchQuery
  })
})

const getCategoryName = (catId) => {
  const cat = categories.value.find(c => c.id === catId)
  return cat ? cat.name : 'Other'
}

const getFirstImage = (imageUrls) => {
  if (!imageUrls) return null
  try {
    const arr = JSON.parse(imageUrls)
    if (Array.isArray(arr) && arr.length > 0) {
      return arr[0].startsWith('http') ? arr[0] : FILE_BASE_URL + arr[0]
    }
  } catch {
    return imageUrls.startsWith('http') ? imageUrls : FILE_BASE_URL + imageUrls
  }
  return null
}

const conditionLabel = (cond) => {
  const map = { NEW: 'New', LIKE_NEW: 'Like New', GOOD: 'Good', FAIR: 'Fair' }
  return map[cond] || cond
}

const statusTagType = (status) => {
  const map = {
    ON_SALE: 'success', LOCKED: 'warning', SOLD: 'info',
    PENDING_REVIEW: 'primary', REJECTED: 'danger', UNPUBLISHED: 'info',
    PENDING_CONFIRM: 'warning', IN_PROGRESS: 'primary',
    COMPLETED: 'success', CANCELLED: 'danger'
  }
  return map[status] || 'info'
}

const isFavorited = (itemId) => favoriteIds.value.includes(itemId)

// Favorite toggle
const handleToggleFavorite = async (item) => {
  if (!currentUser.value) {
    authMode.value = 'login'
    authVisible.value = true
    return
  }
  try {
    const res = await toggleFavorite({ userId: currentUser.value.id, itemId: item.id })
    if (res.data.favorited) {
      ElMessage.success('Added to favorites!')
    } else {
      ElMessage.info('Removed from favorites')
    }
    loadUserData()
  } catch (err) {
    ElMessage.error('Failed to update favorite')
  }
}

// Item Detail & Comments
const openDetailModal = async (item) => {
  selectedItem.value = item
  newComment.value = ''
  detailVisible.value = true
  try {
    const res = await getComments(item.id)
    comments.value = res.data
  } catch {
    comments.value = []
  }
}

const submitComment = async () => {
  if (!currentUser.value) {
    authMode.value = 'login'
    authVisible.value = true
    return
  }
  if (!newComment.value.trim()) return
  try {
    await addComment({
      itemId: selectedItem.value.id,
      userId: currentUser.value.id,
      content: newComment.value.trim()
    })
    newComment.value = ''
    const res = await getComments(selectedItem.value.id)
    comments.value = res.data
    ElMessage.success('Comment posted!')
  } catch (err) {
    ElMessage.error(err.response?.data?.error || 'Failed to post comment')
  }
}

// Unpublish own listing
const handleUnpublish = async (itemId) => {
  try {
    await unpublishItem(itemId, currentUser.value.id)
    ElMessage.success('Listing unpublished')
    loadUserData()
    loadData()
  } catch (err) {
    ElMessage.error(err.response?.data?.error || 'Failed to unpublish')
  }
}

// Auth
const submitAuth = async () => {
  try {
    const res = authMode.value === 'login'
      ? await loginUser({ username: authForm.value.username, password: authForm.value.password })
      : await registerUser(authForm.value)
    currentUser.value = res.data
    localStorage.setItem('campus_user', JSON.stringify(res.data))
    authVisible.value = false
    ElMessage.success(authMode.value === 'login' ? 'Welcome back!' : 'Registration successful!')
    loadUserData()
    if (currentUser.value.role === 'ADMIN') loadPending()
  } catch (err) {
    ElMessage.error(err.response?.data?.error || 'Authentication error')
  }
}

const logout = () => {
  currentUser.value = null
  favoriteIds.value = []
  localStorage.removeItem('campus_user')
  activeTab.value = 'market'
  ElMessage.info('Logged out')
}

// Image upload
const handleImageUpload = async (event) => {
  const file = event.target.files[0]
  if (!file) return
  uploading.value = true
  try {
    const res = await uploadImage(file)
    itemForm.value.imageUrls = JSON.stringify([res.data.url])
    ElMessage.success('Image uploaded!')
  } catch {
    ElMessage.error('Failed to upload image')
  } finally {
    uploading.value = false
  }
}

// Publish item
const openPublish = () => {
  if (!currentUser.value) {
    authMode.value = 'login'
    authVisible.value = true
    return
  }
  publishVisible.value = true
}

const submitItem = async () => {
  if (!itemForm.value.title || !itemForm.value.price || !itemForm.value.categoryId) {
    ElMessage.warning('Please fill in all required fields')
    return
  }
  try {
    await createItem({
      ...itemForm.value,
      price: Number(itemForm.value.price),
      sellerId: currentUser.value.id
    })
    publishVisible.value = false
    itemForm.value = { title: '', description: '', price: '', categoryId: null, itemCondition: 'GOOD', imageUrls: '' }
    ElMessage.success('Listing submitted! It will appear after admin approval.')
    loadUserData()
    if (currentUser.value.role === 'ADMIN') loadPending()
  } catch (err) {
    ElMessage.error(err.response?.data?.error || 'Failed to publish listing')
  }
}

// Place order
const openOrderModal = (item) => {
  if (!currentUser.value) {
    authMode.value = 'login'
    authVisible.value = true
    return
  }
  selectedItem.value = item
  orderForm.value.meetupNote = ''
  orderVisible.value = true
}

const submitOrder = async () => {
  try {
    await placeOrder({
      itemId: selectedItem.value.id,
      buyerId: currentUser.value.id,
      meetupNote: orderForm.value.meetupNote
    })
    orderVisible.value = false
    detailVisible.value = false
    ElMessage.success('Order placed! The item is now locked for you.')
    loadData()
    loadUserData()
  } catch (err) {
    ElMessage.error(err.response?.data?.error || 'Failed to place order')
  }
}

// Update order status
const changeOrderStatus = async (orderId, status) => {
  try {
    await updateOrderStatus(orderId, { status, userId: String(currentUser.value.id) })
    ElMessage.success('Order status updated!')
    loadUserData()
    loadData()
  } catch (err) {
    ElMessage.error(err.response?.data?.error || 'Failed to update status')
  }
}

// Admin moderation
const handleReview = async (itemId, action) => {
  let reason = ''
  if (action === 'REJECT') {
    const { value } = await ElMessageBox.prompt('Enter rejection reason:', 'Reject Listing', {
      confirmButtonText: 'Reject',
      cancelButtonText: 'Cancel'
    })
    reason = value || 'Does not meet guidelines'
  }
  try {
    await reviewItem(itemId, { adminId: String(currentUser.value.id), action, reason })
    ElMessage.success(action === 'APPROVE' ? 'Listing approved!' : 'Listing rejected')
    loadPending()
    loadData()
  } catch (err) {
    ElMessage.error(err.response?.data?.error || 'Moderation error')
  }
}
</script>

<template>
  <div class="app-shell">
    <!-- Top Navbar -->
    <header class="navbar">
      <div class="nav-inner">
        <div class="brand" @click="activeTab = 'market'">
          <span class="brand-icon"><el-icon><ShoppingBag /></el-icon></span>
          <span class="brand-text">Campus<span>Market</span></span>
        </div>

        <nav class="nav-links">
          <button :class="{ active: activeTab === 'market' }" @click="activeTab = 'market'">
            Marketplace
          </button>
          <button
            v-if="currentUser"
            :class="{ active: activeTab === 'hub' }"
            @click="activeTab = 'hub'; loadUserData()"
          >
            My Hub
          </button>
          <button
            v-if="currentUser?.role === 'ADMIN'"
            :class="{ active: activeTab === 'admin' }"
            @click="activeTab = 'admin'; loadPending()"
          >
            <el-icon><Setting /></el-icon> Admin
            <span v-if="pendingItems.length" class="badge-dot">{{ pendingItems.length }}</span>
          </button>
        </nav>

        <div class="nav-actions">
          <el-button type="primary" :icon="Plus" round @click="openPublish">
            Sell Item
          </el-button>

          <template v-if="currentUser">
            <div class="user-chip">
              <el-icon><User /></el-icon>
              <span>{{ currentUser.nickname }}</span>
              <el-button link type="danger" size="small" @click="logout">Logout</el-button>
            </div>
          </template>
          <el-button v-else round @click="authMode = 'login'; authVisible = true">
            Sign In
          </el-button>
        </div>
      </div>
    </header>

    <!-- Main Content -->
    <main class="container">
      <!-- 1. MARKETPLACE FEED -->
      <section v-if="activeTab === 'market'">
        <div class="hero-card">
          <h1>Campus Secondhand Book & Item Marketplace</h1>
          <p>Buy and sell textbooks, electronics, and dorm essentials safely within your campus community.</p>
          <div class="search-bar">
            <el-input
              v-model="searchQuery"
              placeholder="Search books, laptops, headphones..."
              size="large"
              :prefix-icon="Search"
              clearable
            />
          </div>
        </div>

        <!-- Categories -->
        <div class="category-pills">
          <button :class="['pill', { active: selectedCategory === null }]" @click="selectedCategory = null">
            All Items
          </button>
          <button
            v-for="cat in categories"
            :key="cat.id"
            :class="['pill', { active: selectedCategory === cat.id }]"
            @click="selectedCategory = cat.id"
          >
            {{ cat.name }}
          </button>
        </div>

        <!-- Item Cards Grid -->
        <div v-if="filteredItems.length" class="items-grid">
          <div v-for="item in filteredItems" :key="item.id" class="item-card">
            <div class="item-img-wrap" @click="openDetailModal(item)" style="cursor: pointer;">
              <img v-if="getFirstImage(item.imageUrls)" :src="getFirstImage(item.imageUrls)" :alt="item.title" />
              <div v-else class="img-placeholder">
                <el-icon :size="40"><Picture /></el-icon>
              </div>
              <el-tag class="status-tag" :type="statusTagType(item.status)" size="small" effect="dark">
                {{ item.status }}
              </el-tag>
              <button class="fav-btn" @click.stop="handleToggleFavorite(item)" :title="isFavorited(item.id) ? 'Remove from Favorites' : 'Save to Favorites'">
                <el-icon :color="isFavorited(item.id) ? '#f59e0b' : '#64748b'" :size="18">
                  <StarFilled v-if="isFavorited(item.id)" />
                  <Star v-else />
                </el-icon>
              </button>
            </div>
            <div class="item-body">
              <div class="item-meta">
                <span class="cat-label">{{ getCategoryName(item.categoryId) }}</span>
                <span class="cond-label">{{ conditionLabel(item.itemCondition) }}</span>
              </div>
              <h3 class="item-title" @click="openDetailModal(item)" style="cursor: pointer;">{{ item.title }}</h3>
              <p class="item-desc">{{ item.description }}</p>
              <div class="item-footer">
                <span class="item-price">¥{{ Number(item.price).toFixed(2) }}</span>
                <div style="display: flex; gap: 6px;">
                  <el-button size="small" circle :icon="ChatDotRound" @click="openDetailModal(item)" title="View Details & Comments" />
                  <el-button
                    type="primary"
                    size="small"
                    round
                    :disabled="item.status !== 'ON_SALE'"
                    @click="openOrderModal(item)"
                  >
                    Order Now
                  </el-button>
                </div>
              </div>
            </div>
          </div>
        </div>
        <el-empty v-else description="No items found in this category" />
      </section>

      <!-- 2. MY HUB (ORDERS, MY LISTINGS, FAVORITES) -->
      <section v-if="activeTab === 'hub'" class="panel-section">
        <h2>My Hub</h2>
        <el-tabs>
          <el-tab-pane label="Purchases">
            <el-table :data="buyerOrders" stripe style="width: 100%">
              <el-table-column prop="orderNo" label="Order #" width="160" />
              <el-table-column prop="priceSnapshot" label="Price">
                <template #default="{ row }">¥{{ Number(row.priceSnapshot).toFixed(2) }}</template>
              </el-table-column>
              <el-table-column prop="status" label="Status">
                <template #default="{ row }">
                  <el-tag :type="statusTagType(row.status)">{{ row.status }}</el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="meetupNote" label="Meetup Note" />
              <el-table-column label="Action" width="220">
                <template #default="{ row }">
                  <el-button v-if="row.status === 'IN_PROGRESS'" type="success" size="small" @click="changeOrderStatus(row.id, 'COMPLETED')">
                    Confirm Receipt
                  </el-button>
                  <el-button v-if="row.status === 'PENDING_CONFIRM' || row.status === 'IN_PROGRESS'" type="danger" size="small" plain @click="changeOrderStatus(row.id, 'CANCELLED')">
                    Cancel
                  </el-button>
                </template>
              </el-table-column>
            </el-table>
          </el-tab-pane>

          <el-tab-pane label="Sales">
            <el-table :data="sellerOrders" stripe style="width: 100%">
              <el-table-column prop="orderNo" label="Order #" width="160" />
              <el-table-column prop="priceSnapshot" label="Price">
                <template #default="{ row }">¥{{ Number(row.priceSnapshot).toFixed(2) }}</template>
              </el-table-column>
              <el-table-column prop="status" label="Status">
                <template #default="{ row }">
                  <el-tag :type="statusTagType(row.status)">{{ row.status }}</el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="meetupNote" label="Meetup Note" />
              <el-table-column label="Action" width="220">
                <template #default="{ row }">
                  <el-button v-if="row.status === 'PENDING_CONFIRM'" type="primary" size="small" @click="changeOrderStatus(row.id, 'IN_PROGRESS')">
                    Accept Order
                  </el-button>
                  <el-button v-if="row.status === 'PENDING_CONFIRM'" type="danger" size="small" plain @click="changeOrderStatus(row.id, 'CANCELLED')">
                    Reject
                  </el-button>
                </template>
              </el-table-column>
            </el-table>
          </el-tab-pane>

          <el-tab-pane label="My Listings">
            <el-table :data="myListings" stripe style="width: 100%">
              <el-table-column prop="title" label="Title" />
              <el-table-column prop="price" label="Price" width="120">
                <template #default="{ row }">¥{{ Number(row.price).toFixed(2) }}</template>
              </el-table-column>
              <el-table-column prop="status" label="Status" width="160">
                <template #default="{ row }">
                  <el-tag :type="statusTagType(row.status)">{{ row.status }}</el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="rejectReason" label="Note / Reject Reason" />
              <el-table-column label="Action" width="140">
                <template #default="{ row }">
                  <el-button v-if="row.status === 'ON_SALE'" type="warning" size="small" plain @click="handleUnpublish(row.id)">
                    Unpublish
                  </el-button>
                </template>
              </el-table-column>
            </el-table>
          </el-tab-pane>

          <el-tab-pane label="Favorites">
            <div v-if="favoriteItems.length" class="items-grid" style="margin-top: 12px;">
              <div v-for="item in favoriteItems" :key="item.id" class="item-card">
                <div class="item-body">
                  <h3 class="item-title">{{ item.title }}</h3>
                  <p class="item-desc">{{ item.description }}</p>
                  <div class="item-footer">
                    <span class="item-price">¥{{ Number(item.price).toFixed(2) }}</span>
                    <div style="display: flex; gap: 6px;">
                      <el-button size="small" type="danger" plain @click="handleToggleFavorite(item)">Remove</el-button>
                      <el-button type="primary" size="small" round :disabled="item.status !== 'ON_SALE'" @click="openOrderModal(item)">
                        Order
                      </el-button>
                    </div>
                  </div>
                </div>
              </div>
            </div>
            <el-empty v-else description="You haven't saved any favorites yet" />
          </el-tab-pane>
        </el-tabs>
      </section>

      <!-- 3. ADMIN MODERATION PANEL -->
      <section v-if="activeTab === 'admin'" class="panel-section">
        <div class="section-head">
          <h2>Admin Moderation Dashboard</h2>
          <el-tag type="warning"><el-icon><Clock /></el-icon> Pending Review: {{ pendingItems.length }}</el-tag>
        </div>
        <el-table :data="pendingItems" stripe style="width: 100%">
          <el-table-column prop="id" label="ID" width="70" />
          <el-table-column prop="title" label="Title" />
          <el-table-column prop="price" label="Price" width="120">
            <template #default="{ row }">¥{{ Number(row.price).toFixed(2) }}</template>
          </el-table-column>
          <el-table-column prop="description" label="Description" />
          <el-table-column label="Action" width="210">
            <template #default="{ row }">
              <el-button type="success" size="small" :icon="Check" @click="handleReview(row.id, 'APPROVE')">Approve</el-button>
              <el-button type="danger" size="small" :icon="Close" @click="handleReview(row.id, 'REJECT')">Reject</el-button>
            </template>
          </el-table-column>
        </el-table>
      </section>
    </main>

    <!-- ITEM DETAIL & COMMENTS MODAL -->
    <el-dialog v-model="detailVisible" :title="selectedItem?.title || 'Item Details'" width="560px">
      <div v-if="selectedItem">
        <div class="detail-top">
          <div class="detail-img">
            <img v-if="getFirstImage(selectedItem.imageUrls)" :src="getFirstImage(selectedItem.imageUrls)" />
            <el-icon v-else :size="48" color="#cbd5e1"><Picture /></el-icon>
          </div>
          <div class="detail-info">
            <p class="price-big">¥{{ Number(selectedItem.price).toFixed(2) }}</p>
            <p style="margin: 6px 0; color: #64748b;">
              {{ getCategoryName(selectedItem.categoryId) }} · {{ conditionLabel(selectedItem.itemCondition) }}
            </p>
            <p style="margin-bottom: 12px;">{{ selectedItem.description }}</p>
            <el-button type="primary" round :disabled="selectedItem.status !== 'ON_SALE'" @click="openOrderModal(selectedItem)">
              Order Now
            </el-button>
          </div>
        </div>

        <el-divider>Comments / Q&A ({{ comments.length }})</el-divider>

        <div class="comment-list">
          <div v-for="c in comments" :key="c.id" class="comment-item">
            <strong>{{ c.nickname }}:</strong> {{ c.content }}
          </div>
          <p v-if="!comments.length" style="color: #94a3b8; font-size: 13px;">No comments yet. Ask the seller a question!</p>
        </div>

        <div class="comment-form">
          <el-input v-model="newComment" placeholder="Write a question or comment..." @keyup.enter="submitComment" />
          <el-button type="primary" @click="submitComment">Post</el-button>
        </div>
      </div>
    </el-dialog>

    <!-- SIGN IN / REGISTER MODAL -->
    <el-dialog v-model="authVisible" :title="authMode === 'login' ? 'Sign In' : 'Create Account'" width="400px">
      <el-form label-position="top">
        <el-form-item label="Username">
          <el-input v-model="authForm.username" placeholder="e.g. alice" />
        </el-form-item>
        <el-form-item label="Password">
          <el-input v-model="authForm.password" type="password" show-password placeholder="Your password" />
        </el-form-item>
        <template v-if="authMode === 'register'">
          <el-form-item label="Nickname">
            <el-input v-model="authForm.nickname" placeholder="Your display name" />
          </el-form-item>
          <el-form-item label="Contact (WeChat / Phone)">
            <el-input v-model="authForm.contactInfo" placeholder="WeChat: username" />
          </el-form-item>
        </template>
      </el-form>
      <template #footer>
        <el-button link @click="authMode = authMode === 'login' ? 'register' : 'login'">
          {{ authMode === 'login' ? "Don't have an account? Register" : 'Back to Sign In' }}
        </el-button>
        <el-button type="primary" @click="submitAuth">
          {{ authMode === 'login' ? 'Sign In' : 'Register' }}
        </el-button>
      </template>
    </el-dialog>

    <!-- PUBLISH LISTING MODAL -->
    <el-dialog v-model="publishVisible" title="Post a New Listing" width="480px">
      <el-form label-position="top">
        <el-form-item label="Title">
          <el-input v-model="itemForm.title" placeholder="e.g. Java Programming Textbook" />
        </el-form-item>
        <el-row :gutter="12">
          <el-col :span="12">
            <el-form-item label="Price (¥)">
              <el-input v-model="itemForm.price" type="number" placeholder="25.00" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="Condition">
              <el-select v-model="itemForm.itemCondition" style="width: 100%">
                <el-option label="New" value="NEW" />
                <el-option label="Like New" value="LIKE_NEW" />
                <el-option label="Good" value="GOOD" />
                <el-option label="Fair" value="FAIR" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="Category">
          <el-select v-model="itemForm.categoryId" placeholder="Select category" style="width: 100%">
            <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="Description">
          <el-input v-model="itemForm.description" type="textarea" :rows="3" placeholder="Brief description of the item..." />
        </el-form-item>
        <el-form-item label="Upload Image">
          <input type="file" accept="image/*" @change="handleImageUpload" />
          <span v-if="uploading" style="margin-left: 8px; color: #4f46e5;">Uploading...</span>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="publishVisible = false">Cancel</el-button>
        <el-button type="primary" @click="submitItem">Publish</el-button>
      </template>
    </el-dialog>

    <!-- ORDER MODAL -->
    <el-dialog v-model="orderVisible" title="Place Order (Simulated)" width="420px">
      <div v-if="selectedItem" class="order-summary">
        <p><el-icon><Box /></el-icon> <strong>{{ selectedItem.title }}</strong></p>
        <p class="price-big">¥{{ Number(selectedItem.price).toFixed(2) }}</p>
      </div>
      <el-form label-position="top">
        <el-form-item label="Meetup Location & Time (Note)">
          <el-input v-model="orderForm.meetupNote" placeholder="e.g. Library entrance at 15:00" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="orderVisible = false">Cancel</el-button>
        <el-button type="primary" @click="submitOrder">Confirm & Lock Item</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.app-shell { min-height: 100vh; background: var(--bg); }
.navbar { background: #ffffff; border-bottom: 1px solid var(--border); position: sticky; top: 0; z-index: 100; }
.nav-inner { max-width: 1200px; margin: 0 auto; padding: 12px 24px; display: flex; align-items: center; justify-content: space-between; gap: 16px; }
.brand { display: flex; align-items: center; gap: 10px; cursor: pointer; font-size: 20px; font-weight: 800; color: var(--text-main); }
.brand-icon { background: var(--primary); color: #fff; width: 34px; height: 34px; border-radius: 10px; display: grid; place-items: center; }
.brand-text span { color: var(--primary); }
.nav-links { display: flex; gap: 8px; }
.nav-links button { background: transparent; border: none; padding: 8px 14px; border-radius: 8px; font-size: 14px; font-weight: 600; color: var(--text-muted); cursor: pointer; display: flex; align-items: center; gap: 6px; transition: all 0.2s; }
.nav-links button:hover, .nav-links button.active { background: #eef2ff; color: var(--primary); }
.badge-dot { background: #ef4444; color: #fff; font-size: 11px; padding: 1px 6px; border-radius: 999px; }
.nav-actions { display: flex; align-items: center; gap: 12px; }
.user-chip { display: flex; align-items: center; gap: 6px; background: #f1f5f9; padding: 6px 12px; border-radius: 999px; font-size: 13px; font-weight: 600; }
.container { max-width: 1200px; margin: 0 auto; padding: 28px 24px 60px; }
.hero-card { background: linear-gradient(135deg, #4f46e5 0%, #6366f1 100%); color: #fff; padding: 36px 32px; border-radius: 20px; margin-bottom: 24px; box-shadow: 0 10px 25px -5px rgba(79, 70, 229, 0.25); }
.hero-card h1 { font-size: 28px; font-weight: 800; margin-bottom: 8px; }
.hero-card p { font-size: 15px; opacity: 0.92; margin-bottom: 20px; }
.search-bar { max-width: 520px; }
.category-pills { display: flex; flex-wrap: wrap; gap: 10px; margin-bottom: 24px; }
.pill { background: #fff; border: 1px solid var(--border); color: var(--text-muted); padding: 8px 18px; border-radius: 999px; font-size: 14px; font-weight: 600; cursor: pointer; transition: all 0.2s; }
.pill:hover { border-color: var(--primary); color: var(--primary); }
.pill.active { background: var(--primary); border-color: var(--primary); color: #fff; }
.items-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(260px, 1fr)); gap: 20px; }
.item-card { background: #fff; border: 1px solid var(--border); border-radius: 16px; overflow: hidden; transition: transform 0.2s, box-shadow 0.2s; display: flex; flex-direction: column; }
.item-card:hover { transform: translateY(-4px); box-shadow: 0 12px 24px -8px rgba(15, 23, 42, 0.12); }
.item-img-wrap { position: relative; height: 185px; background: #f1f5f9; display: grid; place-items: center; overflow: hidden; }
.item-img-wrap img { width: 100%; height: 100%; object-fit: cover; }
.img-placeholder { color: #cbd5e1; }
.status-tag { position: absolute; top: 10px; right: 10px; }
.fav-btn { position: absolute; top: 10px; left: 10px; background: rgba(255, 255, 255, 0.9); border: none; border-radius: 50%; width: 32px; height: 32px; display: grid; place-items: center; cursor: pointer; box-shadow: 0 2px 6px rgba(0,0,0,0.1); }
.item-body { padding: 16px; display: flex; flex-direction: column; flex: 1; }
.item-meta { display: flex; justify-content: space-between; font-size: 12px; font-weight: 600; margin-bottom: 8px; }
.cat-label { color: var(--primary); }
.cond-label { color: var(--text-muted); }
.item-title { font-size: 16px; font-weight: 700; margin-bottom: 6px; color: var(--text-main); }
.item-desc { font-size: 13px; color: var(--text-muted); margin-bottom: 16px; display: -webkit-box; -webkit-line-clamp: 2; -webkit-box-orient: vertical; overflow: hidden; flex: 1; }
.item-footer { display: flex; align-items: center; justify-content: space-between; }
.item-price { font-size: 19px; font-weight: 800; color: var(--text-main); }
.panel-section { background: #fff; padding: 24px; border-radius: 16px; border: 1px solid var(--border); }
.section-head { display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px; }
.order-summary { background: #f8fafc; padding: 14px; border-radius: 10px; margin-bottom: 16px; }
.price-big { font-size: 22px; font-weight: 800; color: var(--primary); margin-top: 4px; }
.detail-top { display: flex; gap: 16px; align-items: flex-start; }
.detail-img { width: 160px; height: 140px; background: #f1f5f9; border-radius: 12px; overflow: hidden; display: grid; place-items: center; flex-shrink: 0; }
.detail-img img { width: 100%; height: 100%; object-fit: cover; }
.comment-list { max-height: 200px; overflow-y: auto; margin-bottom: 12px; display: flex; flex-direction: column; gap: 8px; }
.comment-item { background: #f8fafc; padding: 8px 12px; border-radius: 8px; font-size: 13px; }
.comment-form { display: flex; gap: 8px; }
</style>