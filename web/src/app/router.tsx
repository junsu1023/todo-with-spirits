import { createBrowserRouter, Navigate } from 'react-router-dom'
import { AccountPage } from '@/page/AccountPage'
import { CustomerSupportPage } from '@/page/CustomerSupportPage'
import { DisplayPage } from '@/page/DisplayPage'
// 숲 준비 중이라 사용 안 함 (아래 FOREST 라우트 참고)
// import ForestPage from '@/page/ForestPage'
import { JoinPage } from '@/page/JoinPage'
import { KakaoCallbackPage } from '@/page/KakaoCallbackPage'
import { LoginPage } from '@/page/LoginPage'
import { MePage } from '@/page/MePage'
import { PlanPage } from '@/page/PlanPage'
// 기록 탭 제거: 서버 기록 API 삭제(back becd231), android에도 기록 화면 없음
// import RecordPage from '@/page/RecordPage'
import { SettingPage } from '@/page/SettingPage'
import { TodayPage } from '@/page/TodayPage'
import { AppLayout } from '@/shared/layout/AppLayout'
import { ROUTES } from '@/shared/routes'
import { GuestOnlyRoute, ProtectedRoute, RootRedirect } from './route-guards'

export const router = createBrowserRouter([
	{
		path: ROUTES.ROOT,
		element: <RootRedirect />,
	},
	{
		path: ROUTES.LOGIN,
		element: (
			<GuestOnlyRoute>
				<LoginPage />
			</GuestOnlyRoute>
		),
	},
	{
		path: '/join',
		element: (
			<GuestOnlyRoute>
				<JoinPage />
			</GuestOnlyRoute>
		),
	},
	{
		path: '/oauth/kakao',
		element: <KakaoCallbackPage />,
	},
	{
		element: (
			<ProtectedRoute>
				<AppLayout />
			</ProtectedRoute>
		),
		children: [
			{
				path: ROUTES.TODAY,
				element: <TodayPage />,
			},
			{
				path: ROUTES.PLAN,
				element: <PlanPage />,
			},
			{
				path: ROUTES.MYPAGE,
				element: <MePage />,
			},
			{
				path: ROUTES.MYPAGE_SETTING,
				element: <SettingPage />,
				children: [
					{
						path: ROUTES.MYPAGE_SETTING_ACCOUNT,
						element: <AccountPage />,
					},
					{
						path: ROUTES.MYPAGE_SETTING_DISPLAY,
						element: <DisplayPage />,
					},
					{
						path: ROUTES.MYPAGE_SUPPORT,
						element: <CustomerSupportPage />,
					},
				],
			},
			{
				path: ROUTES.FOREST,
				// 숲은 아직 준비 중: 주소로 바로 들어와도 오늘 화면으로 보낸다
				// todo: 숲이 준비되면 <ForestPage />로 되돌리기
				// element: <ForestPage />,
				element: <Navigate to={ROUTES.TODAY} replace />,
			},
			// 기록 탭 제거 (위 import 참고)
			// {
			// 	path: ROUTES.RECORD,
			// 	element: <RecordPage />,
			// },
		],
	},
])
