import { useMutation } from '@tanstack/react-query'
import { useState } from 'react'
import { toast } from 'sonner'
import type { loginResponse } from '@/feature/auth/model/type'
import { updateMe } from '@/feature/user/api/mutate'
import welcomeConfettiImage from '@/shared/assets/welcome-confetti.png'
import { Button } from '@/shared/ui/button'
import { ClearableInput } from '@/shared/ui/clearable-input'

interface Props {
	pendingAuth: loginResponse
	onComplete: () => void
}

export function NicknameStep({ pendingAuth, onComplete }: Props) {
	const [nickname, setNickname] = useState('')

	const { mutate, isPending } = useMutation({
		mutationFn: async () => {
			const trimmed = nickname.trim()
			if (trimmed)
				await updateMe({ nickname: trimmed }, pendingAuth.accessToken)
		},
		onSuccess: onComplete,
		onError: () => toast.error('닉네임 저장에 실패했어요.'),
	})

	// 디자인 리뉴얼: 레이아웃은 웹(가운데 카드) 유지, 색·아이콘·문구는 Figma OOW 시안
	return (
		<div className="flex flex-col gap-8">
			<div className="flex flex-col items-center gap-3 text-center">
				{/* Figma OOW 시안의 축하 일러스트 */}
				<img
					src={welcomeConfettiImage}
					alt=""
					className="h-28 w-28"
				/>
				<div className="flex flex-col gap-1">
					<h1 className="text-2xl font-bold text-pont-01">
						가입을 환영합니다!
					</h1>
					<p className="text-sm text-pont-02">
						정령들에게 알려줄 이름을 설정해 주세요.
						<br />
						입력하지 않으면 랜덤으로 지어드려요.
					</p>
				</div>
			</div>

			<div className="flex flex-col gap-5">
				<ClearableInput
					id="nickname"
					type="text"
					placeholder="이름을 입력해주세요"
					aria-label="닉네임"
					value={nickname}
					onChange={(e) => setNickname(e.target.value)}
					onClear={nickname ? () => setNickname('') : undefined}
				/>

				<div className="flex flex-col gap-2">
					<p className="text-center text-xs text-pont-grey">
						(나중에 마이페이지에서 변경할 수 있어요)
					</p>
					<Button
						size="lg"
						className="h-12 w-full rounded-md bg-key-01 text-white hover:bg-key-01-b disabled:bg-back-02 disabled:text-pont-grey disabled:opacity-100"
						disabled={isPending}
						onClick={() => mutate()}
					>
						{isPending ? '저장 중...' : '확인'}
					</Button>
				</div>
			</div>
		</div>
	)
}
