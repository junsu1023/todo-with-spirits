import { Info, Monitor, User } from 'lucide-react'
import { ROUTES } from '@/shared/routes'
import type { Language } from './type'

// Figma 디스플레이 설정 시안: 언어 이름은 각 언어로 표기 (이전: 영어·일본어·중국어)
export const LANGUAGE_LABELS: Record<Language, string> = {
	system: '시스템',
	ko: '한국어',
	en: 'English',
	ja: '日本語',
	zh: '中文',
}

export const LANGUAGE_OPTIONS = Object.values(LANGUAGE_LABELS)

export const labelToLanguage = (label: string): Language =>
	(Object.entries(LANGUAGE_LABELS).find(([, v]) => v === label)?.[0] as Language) ?? 'system'

export const SETTING_ITEMS = [
	{
		icon: User,
		label: '계정 관리',
		navLabel: '계정',
		href: ROUTES.MYPAGE_SETTING_ACCOUNT,
		description: '프로필 정보, 회원 탈퇴',
	},
	{
		icon: Monitor,
		label: '디스플레이 설정',
		navLabel: '디스플레이',
		href: ROUTES.MYPAGE_SETTING_DISPLAY,
		description: '다크모드, 플랜 표시, 테마, 언어',
	},
	{
		icon: Info,
		label: '고객 지원',
		href: ROUTES.MYPAGE_SUPPORT,
		description: '공지사항, 이용안내, FAQ, 약관 및 정책',
	},
] as const
