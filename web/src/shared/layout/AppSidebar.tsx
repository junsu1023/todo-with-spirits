import { useMutation, useQuery } from '@tanstack/react-query'
import {
	// 기록 탭 제거로 사용 안 함
	// BarChart2,
	CalendarDays,
	CalendarRange,
	Lock,
	LogOut,
	TreePine,
	User,
} from 'lucide-react'
import { NavLink, useLocation } from 'react-router-dom'
import { logoutApi } from '@/feature/auth/api/mutate'
import { useAuthStore } from '@/feature/auth/model/authStore'
import { getMe } from '@/feature/user/api/query'
import {
	FOREST_COMING_SOON_MESSAGE,
	notifyComingSoon,
} from '@/shared/lib/comingSoon'
import { Avatar, AvatarFallback, AvatarImage } from '@/shared/ui/avatar'
import { Popover, PopoverContent, PopoverTrigger } from '@/shared/ui/popover'
import {
	Sidebar,
	SidebarContent,
	SidebarFooter,
	SidebarGroup,
	SidebarGroupContent,
	SidebarHeader,
	SidebarMenu,
	SidebarMenuButton,
	SidebarMenuItem,
} from '@/shared/ui/sidebar'
import { ROUTES } from '../routes'

const navItems = [
	{ label: 'Today', icon: CalendarDays, href: ROUTES.TODAY },
	{ label: 'Plan', icon: CalendarRange, href: ROUTES.PLAN },
	// 숲은 아직 준비 중: 눌러도 이동하지 않고 안내만 띄운다
	// todo: 숲이 준비되면 comingSoon을 지운다
	{ label: 'Forest', icon: TreePine, href: ROUTES.FOREST, comingSoon: true },
	// 기록 탭 제거: 서버 기록 API 삭제(back becd231), android에도 기록 화면 없음
	// { label: 'Record', icon: BarChart2, href: ROUTES.RECORD },
	{ label: 'MyPage', icon: User, href: ROUTES.MYPAGE },
]

export function AppSidebar() {
	const { pathname } = useLocation()
	const clearAuth = useAuthStore((state) => state.clearAuth)

	const { data: meData } = useQuery({
		queryKey: ['user', 'me'],
		queryFn: getMe,
	})
	const me = meData?.result === 'success' ? meData.detail : null

	const { mutate: logout } = useMutation({
		mutationFn: logoutApi,
		onSettled: () => {
			clearAuth()
		},
	})

	return (
		<Sidebar>
			<SidebarHeader>
				<div className="px-2 py-3">
					<p className="text-xl font-bold text-pont-01">Todo with Spirits</p>
				</div>
			</SidebarHeader>

			<SidebarContent>
				<SidebarGroup>
					<SidebarGroupContent>
						<SidebarMenu className="gap-2">
							{navItems.map((item) => (
								<SidebarMenuItem key={item.href}>
									{'comingSoon' in item ? (
										// 준비 중 메뉴: 흐리게 + 자물쇠, 누르면 안내 토스트
										<SidebarMenuButton
											onClick={() => notifyComingSoon('forest', FOREST_COMING_SOON_MESSAGE)}
											aria-label={`${item.label} (준비 중)`}
											className="text-pont-grey hover:text-pont-02"
										>
											<item.icon />
											<span>{item.label}</span>
											<Lock className="ml-auto" />
										</SidebarMenuButton>
									) : (
										// 디자인 리뉴얼: 선택된 메뉴는 키 컬러(연두) — 옅은 배경 key-01-op + 아이콘 key-01-b
										<SidebarMenuButton
											isActive={pathname === item.href}
											render={<NavLink to={item.href} />}
											className="text-pont-02 data-active:bg-key-01-op data-active:font-semibold data-active:text-pont-01 data-active:[&_svg]:text-key-01-b"
										>
											<item.icon />
											<span>{item.label}</span>
										</SidebarMenuButton>
									)}
								</SidebarMenuItem>
							))}
						</SidebarMenu>
					</SidebarGroupContent>
				</SidebarGroup>
			</SidebarContent>

			<SidebarFooter>
				<Popover>
					<PopoverTrigger className="w-full rounded-lg hover:bg-sidebar-accent transition-colors">
						<div className="flex items-center gap-3 px-2 py-3">
							<Avatar className="size-9">
								<AvatarImage src="" alt="User avatar" />
								<AvatarFallback className="bg-back-02 text-pont-01">
									{me?.nickname?.[0]?.toUpperCase() ?? 'U'}
								</AvatarFallback>
							</Avatar>
							<div className="flex flex-col text-left">
								<span className="text-sm font-medium text-pont-01">
									{me?.nickname ?? '-'}
								</span>
								<span className="text-xs text-pont-02">
									{me?.role ?? '-'}
								</span>
							</div>
						</div>
					</PopoverTrigger>
					<PopoverContent
						side="top"
						align="start"
						className="w-48 bg-white p-1 ring-stroke-01"
					>
						<button
							type="button"
							onClick={() => logout()}
							className="flex w-full items-center gap-2.5 rounded-md px-3 py-2 text-sm text-sub-02 transition-colors hover:bg-key-02-op"
						>
							<LogOut size={15} />
							로그아웃
						</button>
					</PopoverContent>
				</Popover>
			</SidebarFooter>
		</Sidebar>
	)
}
