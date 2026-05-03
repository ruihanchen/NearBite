import { useState, FormEvent } from 'react'
import toast from 'react-hot-toast'
import { getErrorMessage } from '../api/client'
import {
    useMyRestaurant,
    useRestaurantOrders,
    useRestaurantMenu,
    useUpdateOrderStatus,
    useCreateMenuItem,
    useUpdateMenuItem,
    useDeleteMenuItem,
} from '../hooks/queries'
import { useOrderWebSocket } from '../hooks/useOrderWebSocket'
import type { MenuItemResponse } from '../api/types'
import { STATUS_BADGE } from '../constants/order'
import { Button } from '../components/ui/button'
import {
    AlertDialog,
    AlertDialogAction,
    AlertDialogCancel,
    AlertDialogContent,
    AlertDialogDescription,
    AlertDialogFooter,
    AlertDialogHeader,
    AlertDialogTitle,
    AlertDialogTrigger,
} from '../components/ui/alert-dialog'
import Spinner from '../components/Spinner'

const PLATFORM_FEE_RATE = 0.15

interface MenuFormState {
    name: string
    description: string
    price: string
    available: boolean
}

const EMPTY_FORM: MenuFormState = { name: '', description: '', price: '', available: true }

export default function OwnerDashboard() {
    const { data: restaurant, isLoading: loadingRestaurant } = useMyRestaurant()
    const { data: orders = [] } = useRestaurantOrders(restaurant?.id)
    const { data: menuItems = [] } = useRestaurantMenu(restaurant?.id)
    useOrderWebSocket('restaurant')

    const updateStatus = useUpdateOrderStatus(restaurant?.id)
    const createItem = useCreateMenuItem(restaurant?.id)
    const updateItem = useUpdateMenuItem(restaurant?.id)
    const toggleAvail = useUpdateMenuItem(restaurant?.id)
    const deleteItem = useDeleteMenuItem(restaurant?.id)

    const [activeTab, setActiveTab] = useState<'orders' | 'menu'>('orders')
    const [selectedStatus, setSelectedStatus] = useState<Record<number, string>>({})
    const [showMenuForm, setShowMenuForm] = useState(false)
    const [editingItem, setEditingItem] = useState<MenuItemResponse | null>(null)
    const [menuForm, setMenuForm] = useState<MenuFormState>(EMPTY_FORM)
    const [deletingId, setDeletingId] = useState<number | null>(null)
    const [togglingId, setTogglingId] = useState<number | null>(null)

    // form mutations only — toggle has its own isPending via togglingId
    const saving = createItem.isPending || updateItem.isPending

    const deliveredOrders = orders.filter((o) => o.status === 'DELIVERED')
    const grossRevenue = deliveredOrders.reduce((sum, o) => sum + o.totalAmount, 0)
    const platformFee = grossRevenue * PLATFORM_FEE_RATE
    const netEarnings = grossRevenue - platformFee

    const handleUpdateStatus = (orderId: number) => {
        const newStatus = selectedStatus[orderId]
        if (!newStatus) return
        updateStatus.mutate(
            { orderId, status: newStatus },
            {
                onSuccess: () => setSelectedStatus((prev) => ({ ...prev, [orderId]: '' })),
                onError: (err) => toast.error(getErrorMessage(err)),
            },
        )
    }

    const resetMenuForm = () => {
        setMenuForm(EMPTY_FORM)
        setEditingItem(null)
        setShowMenuForm(false)
    }

    const handleEditClick = (item: MenuItemResponse) => {
        setEditingItem(item)
        setMenuForm({
            name: item.name,
            description: item.description || '',
            price: item.price.toString(),
            available: item.available,
        })
        setShowMenuForm(true)
    }

    const handleMenuSubmit = (e: FormEvent) => {
        e.preventDefault()
        if (!restaurant) return

        const payload = {
            name: menuForm.name,
            description: menuForm.description || undefined,
            price: parseFloat(menuForm.price),
            available: menuForm.available,
            restaurantId: restaurant.id,
        }

        const callbacks = {
            onSuccess: () => resetMenuForm(),
            onError: (err: Error) => toast.error(getErrorMessage(err)),
        }

        if (editingItem) {
            updateItem.mutate({ id: editingItem.id, payload }, callbacks)
        } else {
            createItem.mutate(payload, callbacks)
        }
    }

    const handleDeleteItem = (itemId: number) => {
        setDeletingId(itemId)
        deleteItem.mutate(itemId, {
            onSettled: () => setDeletingId(null),
            onError: (err) => toast.error(getErrorMessage(err)),
        })
    }

    const handleToggleAvailable = (item: MenuItemResponse) => {
        if (!restaurant) return
        setTogglingId(item.id)
        toggleAvail.mutate(
            {
                id: item.id,
                payload: {
                    name: item.name,
                    description: item.description,
                    price: item.price,
                    available: !item.available,
                    restaurantId: restaurant.id,
                },
            },
            {
                onSettled: () => setTogglingId(null),
                onError: (err) => toast.error(getErrorMessage(err)),
            },
        )
    }

    if (loadingRestaurant) return <Spinner />

    if (!restaurant) {
        return (
            <div className="text-center py-12 text-stone-500">
                <h2 className="text-xl font-semibold text-stone-800 mb-2">No restaurant found</h2>
                <p>Create a restaurant first to see your dashboard.</p>
            </div>
        )
    }

    return (
        <div className="max-w-3xl mx-auto p-6">
            <div className="mb-6">
                <h1 className="text-2xl font-bold text-stone-800">{restaurant.name}</h1>
                {restaurant.cuisineType && (
                    <span className="inline-block bg-stone-100 px-2.5 py-0.5 rounded text-sm text-stone-500 mt-1">
            {restaurant.cuisineType}
          </span>
                )}
            </div>

            <div className="bg-white rounded-lg shadow-card p-5 mb-6">
                <div className="flex justify-between">
                    {[
                        { label: 'Completed Orders', value: String(deliveredOrders.length), color: 'text-stone-800' },
                        { label: 'Gross Revenue', value: `$${grossRevenue.toFixed(2)}`, color: 'text-stone-800' },
                        { label: 'Platform Fee (15%)', value: `-$${platformFee.toFixed(2)}`, color: 'text-orange-600' },
                        { label: 'Net Earnings', value: `$${netEarnings.toFixed(2)}`, color: 'text-teal-600 font-bold' },
                    ].map(({ label, value, color }) => (
                        <div key={label} className="flex flex-col items-center">
                            <span className="text-xs text-stone-400 mb-1">{label}</span>
                            <span className={`text-lg font-semibold ${color}`}>{value}</span>
                        </div>
                    ))}
                </div>
            </div>

            <div className="flex border-b-2 border-stone-200 mb-6">
                {(['orders', 'menu'] as const).map((tab) => (
                    <button
                        key={tab}
                        onClick={() => setActiveTab(tab)}
                        className={`px-5 py-2 bg-transparent border-none text-sm cursor-pointer border-b-2 -mb-[2px] transition-colors ${
                            activeTab === tab
                                ? 'text-orange-600 border-orange-600 font-semibold'
                                : 'text-stone-400 border-transparent'
                        }`}
                    >
                        {tab === 'orders' ? `Orders (${orders.length})` : `Menu (${menuItems.length})`}
                    </button>
                ))}
            </div>

            {activeTab === 'orders' && (
                <>
                    {orders.length === 0 ? (
                        <p className="text-stone-400 py-8">No orders yet</p>
                    ) : (
                        <div className="flex flex-col gap-4">
                            {orders.map((order) => (
                                <div key={order.id} className="bg-white rounded-lg shadow-card p-5">
                                    <div className="flex justify-between items-start mb-3">
                                        <div>
                                            <h3 className="font-semibold text-stone-800">Order #{order.id}</h3>
                                            <span className="text-stone-400 text-xs">{new Date(order.orderTime).toLocaleString()}</span>
                                        </div>
                                        <span className={`inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium ${STATUS_BADGE[order.status] || 'bg-stone-100 text-stone-600'}`}>
                      {order.status.replace(/_/g, ' ')}
                    </span>
                                    </div>

                                    <div className="border-t border-b border-stone-100 py-2 mb-2">
                                        {order.items.map((item) => (
                                            <div key={item.menuItemId} className="flex justify-between py-0.5 text-stone-500 text-sm">
                                                <span>{item.name} &times; {item.quantity}</span>
                                                <span>${(item.price * item.quantity).toFixed(2)}</span>
                                            </div>
                                        ))}
                                    </div>

                                    <div className="flex justify-between items-center">
                                        <div>
                                            <span className="text-stone-400 text-sm mr-4">Deliver to: {order.deliveryAddress}</span>
                                            <span className="font-semibold text-stone-800">${order.totalAmount.toFixed(2)}</span>
                                        </div>

                                        {order.validTransitions.length > 0 && (
                                            <div className="flex items-center gap-2">
                                                <select
                                                    value={selectedStatus[order.id] || ''}
                                                    onChange={(e) => setSelectedStatus((prev) => ({ ...prev, [order.id]: e.target.value }))}
                                                    className="h-8 px-2 py-1 border border-stone-300 rounded text-sm"
                                                >
                                                    <option value="">Change status...</option>
                                                    {order.validTransitions.map((s) => (
                                                        <option key={s} value={s}>{s.replace(/_/g, ' ')}</option>
                                                    ))}
                                                </select>
                                                <Button
                                                    size="sm"
                                                    onClick={() => handleUpdateStatus(order.id)}
                                                    disabled={!selectedStatus[order.id]}
                                                >
                                                    Update
                                                </Button>
                                            </div>
                                        )}
                                    </div>
                                </div>
                            ))}
                        </div>
                    )}
                </>
            )}

            {activeTab === 'menu' && (
                <>
                    <Button
                        className="bg-teal-600 hover:bg-teal-700 mb-4"
                        onClick={() => { resetMenuForm(); setShowMenuForm(true) }}
                    >
                        + Add Menu Item
                    </Button>

                    {showMenuForm && (
                        <form onSubmit={handleMenuSubmit} className="bg-stone-50 p-4 rounded-lg mb-6">
                            <h3 className="font-semibold text-stone-800 mb-3">{editingItem ? 'Edit Item' : 'New Item'}</h3>
                            <input
                                type="text"
                                placeholder="Item name"
                                aria-label="Item name"
                                value={menuForm.name}
                                onChange={(e) => setMenuForm((prev) => ({ ...prev, name: e.target.value }))}
                                className="w-full px-3 py-2 border border-stone-300 rounded text-sm mb-2 focus:outline-none focus:border-orange-600"
                                required
                            />
                            <input
                                type="text"
                                placeholder="Description (optional)"
                                aria-label="Item description"
                                value={menuForm.description}
                                onChange={(e) => setMenuForm((prev) => ({ ...prev, description: e.target.value }))}
                                className="w-full px-3 py-2 border border-stone-300 rounded text-sm mb-2 focus:outline-none focus:border-orange-600"
                            />
                            <input
                                type="number"
                                step="0.01"
                                placeholder="Price"
                                aria-label="Item price"
                                value={menuForm.price}
                                onChange={(e) => setMenuForm((prev) => ({ ...prev, price: e.target.value }))}
                                className="w-full px-3 py-2 border border-stone-300 rounded text-sm mb-3 focus:outline-none focus:border-orange-600"
                                required
                            />
                            <div className="flex gap-2">
                                <Button type="submit" disabled={saving}>
                                    {saving ? 'Saving...' : editingItem ? 'Save Changes' : 'Add Item'}
                                </Button>
                                <Button type="button" variant="outline" onClick={resetMenuForm}>
                                    Cancel
                                </Button>
                            </div>
                        </form>
                    )}

                    <div className="flex flex-col gap-3">
                        {menuItems.map((item) => (
                            <div key={item.id} className={`flex justify-between items-center p-4 bg-white rounded-lg shadow-card ${!item.available ? 'opacity-50' : ''}`}>
                                <div>
                                    <h3 className="font-semibold text-stone-800">{item.name}</h3>
                                    {item.description && <p className="text-stone-500 text-sm">{item.description}</p>}
                                    <span className="font-semibold text-stone-700">${item.price.toFixed(2)}</span>
                                </div>
                                <div className="flex items-center gap-2">
                                    <button
                                        onClick={() => handleToggleAvailable(item)}
                                        disabled={togglingId === item.id}
                                        className={`px-2 py-1 border-none rounded text-xs cursor-pointer ${
                                            item.available ? 'bg-teal-50 text-teal-700' : 'bg-rose-50 text-rose-600'
                                        }`}
                                    >
                                        {item.available ? 'Available' : 'Unavailable'}
                                    </button>
                                    <Button variant="outline" size="sm" onClick={() => handleEditClick(item)}>
                                        Edit
                                    </Button>
                                    <AlertDialog>
                                        <AlertDialogTrigger asChild>
                                            <button
                                                disabled={deletingId === item.id}
                                                className="px-2 py-1 bg-transparent border border-rose-500 text-rose-500 rounded text-xs cursor-pointer hover:bg-rose-500 hover:text-white disabled:opacity-50"
                                            >
                                                Delete
                                            </button>
                                        </AlertDialogTrigger>
                                        <AlertDialogContent>
                                            <AlertDialogHeader>
                                                <AlertDialogTitle>Delete this menu item?</AlertDialogTitle>
                                                <AlertDialogDescription>This action cannot be undone.</AlertDialogDescription>
                                            </AlertDialogHeader>
                                            <AlertDialogFooter>
                                                <AlertDialogCancel>Keep Item</AlertDialogCancel>
                                                <AlertDialogAction onClick={() => handleDeleteItem(item.id)}>
                                                    Yes, Delete
                                                </AlertDialogAction>
                                            </AlertDialogFooter>
                                        </AlertDialogContent>
                                    </AlertDialog>
                                </div>
                            </div>
                        ))}
                    </div>
                </>
            )}
        </div>
    )
}