import { useQuery, useInfiniteQuery, useMutation, useQueryClient } from '@tanstack/react-query'
import client from '../api/client'
import { DEFAULT_CENTER, DEFAULT_RADIUS } from '../constants/location'
import type {
    RestaurantResponse,
    MenuItemResponse,
    MenuItemPayload,
    ReviewPayload,
    ReviewResponse,
    OrderResponse,
    PageResponse,
    BalanceResponse,
} from '../api/types'

export function useNearbyRestaurants() {
    return useQuery({
        queryKey: ['restaurants', 'nearby'],
        queryFn: async () => {
            const res = await client.get<RestaurantResponse[]>('/restaurants/nearby', {
                params: { lat: DEFAULT_CENTER[0], lng: DEFAULT_CENTER[1], radius: DEFAULT_RADIUS },
            })
            return res.data
        },
    })
}

export function useRestaurantDetail(id: string) {
    return useQuery({
        queryKey: ['restaurant', id],
        queryFn: async () => {
            const [restRes, menuRes, reviewRes] = await Promise.all([
                client.get<RestaurantResponse>(`/restaurants/${id}`),
                client.get<MenuItemResponse[]>(`/menu/restaurant/${id}`),
                client.get<ReviewResponse[]>(`/reviews/restaurant/${id}`),
            ])
            return {
                restaurant: restRes.data,
                menuItems: menuRes.data,
                reviews: reviewRes.data,
            }
        },
        enabled: !!id,
    })
}

export function useMyRestaurant() {
    return useQuery({
        queryKey: ['restaurant', 'mine'],
        queryFn: async () => {
            const res = await client.get<RestaurantResponse>('/restaurants/mine')
            return res.data
        },
    })
}

export function useRestaurantOrders(restaurantId: number | undefined) {
    return useQuery({
        queryKey: ['orders', 'restaurant', restaurantId],
        queryFn: async () => {
            const res = await client.get<PageResponse<OrderResponse>>(
                `/orders/restaurant/${restaurantId}`,
                { params: { size: 100 } },
            )
            return res.data.content
        },
        enabled: !!restaurantId,
        refetchInterval: 15_000, // owner dashboard polls for new orders
    })
}

export function useRestaurantMenu(restaurantId: number | undefined) {
    return useQuery({
        queryKey: ['menu', restaurantId],
        queryFn: async () => {
            const res = await client.get<MenuItemResponse[]>(`/menu/restaurant/${restaurantId}`)
            return res.data
        },
        enabled: !!restaurantId,
    })
}

// all keys prefixed with ['favorites'] so useToggleFavorite can invalidate them in one shot
export function useFavoriteIds(enabled: boolean) {
    return useQuery({
        queryKey: ['favorites', 'ids'],
        queryFn: async () => {
            const res = await client.get<number[]>('/favorites')
            return new Set(res.data)
        },
        enabled,
    })
}

export function useFavoriteRestaurants() {
    return useQuery({
        queryKey: ['favorites', 'restaurants'],
        queryFn: async () => {
            const res = await client.get<RestaurantResponse[]>('/favorites/restaurants')
            return res.data
        },
    })
}

export function useIsFavorited(id: string, enabled: boolean) {
    return useQuery({
        queryKey: ['favorites', 'check', id],
        queryFn: async () => {
            const res = await client.get<{ favorited: boolean }>(`/favorites/${id}`)
            return res.data.favorited
        },
        enabled,
    })
}

export function useToggleFavorite() {
    const queryClient = useQueryClient()
    return useMutation({
        mutationFn: async (restaurantId: number) => {
            const res = await client.post<{ favorited: boolean }>(`/favorites/${restaurantId}`)
            return { restaurantId, favorited: res.data.favorited }
        },
        onSuccess: () => {
            queryClient.invalidateQueries({ queryKey: ['favorites'] })
        },
    })
}

export function useBalance() {
    return useQuery({
        queryKey: ['balance'],
        queryFn: async () => {
            const res = await client.get<BalanceResponse>('/wallet/balance')
            return res.data.balance
        },
    })
}

export function useTopUp() {
    const queryClient = useQueryClient()
    return useMutation({
        mutationFn: async (amount: number) => {
            const res = await client.post<BalanceResponse>('/wallet/topup', { amount })
            return res.data.balance
        },
        onSuccess: () => {
            queryClient.invalidateQueries({ queryKey: ['balance'] })
        },
    })
}

export function useSubmitReview(restaurantId: string) {
    const queryClient = useQueryClient()
    return useMutation({
        mutationFn: async (payload: ReviewPayload) => {
            const res = await client.post<ReviewResponse>('/reviews', payload)
            return res.data
        },
        onSuccess: () => {
            queryClient.invalidateQueries({ queryKey: ['restaurant', restaurantId] })
        },
    })
}

export function useCreateMenuItem(restaurantId: number | undefined) {
    const queryClient = useQueryClient()
    return useMutation({
        mutationFn: async (payload: MenuItemPayload) => {
            const res = await client.post<MenuItemResponse>('/menu', payload)
            return res.data
        },
        onSuccess: () => {
            if (restaurantId) queryClient.invalidateQueries({ queryKey: ['menu', restaurantId] })
        },
    })
}

export function useUpdateMenuItem(restaurantId: number | undefined) {
    const queryClient = useQueryClient()
    return useMutation({
        mutationFn: async ({ id, payload }: { id: number; payload: MenuItemPayload }) => {
            const res = await client.put<MenuItemResponse>(`/menu/${id}`, payload)
            return res.data
        },
        onSuccess: () => {
            if (restaurantId) queryClient.invalidateQueries({ queryKey: ['menu', restaurantId] })
        },
    })
}

export function useDeleteMenuItem(restaurantId: number | undefined) {
    const queryClient = useQueryClient()
    return useMutation({
        mutationFn: async (id: number) => {
            await client.delete(`/menu/${id}`)
        },
        onSuccess: () => {
            if (restaurantId) queryClient.invalidateQueries({ queryKey: ['menu', restaurantId] })
        },
    })
}

export function useUpdateOrderStatus(restaurantId: number | undefined) {
    const queryClient = useQueryClient()
    return useMutation({
        mutationFn: async ({ orderId, status }: { orderId: number; status: string }) => {
            const res = await client.put<OrderResponse>(`/orders/${orderId}/status?status=${status}`)
            return res.data
        },
        onSuccess: () => {
            if (restaurantId) queryClient.invalidateQueries({ queryKey: ['orders', 'restaurant', restaurantId] })
        },
    })
}

export function useUserOrders() {
    return useInfiniteQuery({
        queryKey: ['orders', 'user'],
        queryFn: async ({ pageParam }) => {
            const res = await client.get<PageResponse<OrderResponse>>('/orders', {
                params: { page: pageParam, size: 20 },
            })
            return res.data
        },
        initialPageParam: 0,
        getNextPageParam: (lastPage) => lastPage.last ? undefined : lastPage.number + 1,
    })
}

export function useCancelOrder() {
    const queryClient = useQueryClient()
    return useMutation({
        mutationFn: async (orderId: number) => {
            const res = await client.put<OrderResponse>(`/orders/${orderId}/cancel`)
            return res.data
        },
        onSuccess: () => {
            queryClient.invalidateQueries({ queryKey: ['orders', 'user'] })
        },
    })
}