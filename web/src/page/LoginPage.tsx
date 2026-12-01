import { Link } from 'react-router-dom'
import { LoginForm } from '@/feature/auth/ui/LoginForm'
import { SocialLoginButtons } from '@/feature/auth/ui/SocialLoginButtons'

// 디자인 리뉴얼: 레이아웃은 웹(가운데 카드) 유지, 색은 Figma OOW 토큰
export function LoginPage() {
	return (
		<main className="flex h-screen items-center justify-center bg-back-01">
			<div className="flex w-full max-w-sm flex-col gap-8 rounded-2xl bg-white p-8 ring-1 ring-stroke-01">
				<div className="flex flex-col gap-1">
					<h1 className="text-2xl font-bold text-pont-01">로그인</h1>
					<p className="text-sm text-pont-02">
						Todo with Spirits에 오신 걸 환영해요
					</p>
				</div>

				<LoginForm />

				<SocialLoginButtons />

				{/* 모바일 시안: 안내 문구 + 회원가입 버튼 (이전: 밑줄 텍스트 링크) */}
				<div className="flex flex-col items-center gap-2">
					<span className="text-xs text-pont-grey">아직 계정이 없으신가요?</span>
					<Link
						to="/join"
						className="flex w-full items-center justify-center rounded-md bg-back-02 py-3 text-sm font-medium text-pont-01 transition-colors hover:bg-stroke-01"
					>
						이메일로 회원가입
					</Link>
				</div>
			</div>
		</main>
	)
}
