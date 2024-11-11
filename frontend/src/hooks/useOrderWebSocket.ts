import { useEffect } from 'react'
import { useQueryClient } from '@tanstack/react-query'
import { useAuth } from '../context/AuthContext'
import SockJS from 'sockjs-client'
import { Client } from '@stomp/stompjs'

const WS_URL = import.meta.env.VITE_WS_URL || 'http://localhost:8080/ws'

export function useOrderWebSocket(queryKeyPrefix: 'user' | 'restaurant') {
    const { user } = useAuth()
    const queryClient = useQueryClient()

    useEffect(() => {
        if (!user) return

        const token = localStorage.getItem('token')
        const stompClient = new Client({
            webSocketFactory: () => new SockJS(WS_URL),
            connectHeaders: {
                Authorization: `Bearer ${token}`,
            },
            onConnect: () => {
                stompClient.subscribe(`/topic/orders/${user.id}`, () => {
                    queryClient.invalidateQueries({ queryKey: ['orders', queryKeyPrefix] })
                })
            },
            debug: () => {},
        })

        stompClient.activate()
        return () => { stompClient.deactivate() }
    }, [user, queryClient, queryKeyPrefix])
}