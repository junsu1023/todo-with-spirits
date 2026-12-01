import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { useEffect, useState } from 'react'
import { sendVerificationEmailForMe, updateMe } from '@/feature/user/api/mutate'
import { getMe, getMySubscription } from '@/feature/user/api/query'
import type { PlanType } from '@/feature/user/model/type'
import { WithdrawDialog } from '@/feature/user/ui/WithdrawDialog'
import { Card } from '@/shared/ui/card'
import {
	Dialog,
	DialogClose,
	DialogPopup,
	DialogTitle,
	DialogTrigger,
} from '@/shared/ui/dialog'

const PROVIDER_LABEL: Record<string, string> = {
	KAKAO: '카카오',
	GOOGLE: '구글',
}

const PLAN_LABEL: Record<PlanType, string> = {
	FREE: '무료 플랜',
	MONTHLY: '월간 구독',
	YEARLY: '연간 구독',
}

function formatDate(iso: string) {
	const d = new Date(iso)
	return `${d.getFullYear()}.${String(d.getMonth() + 1).padStart(2, '0')}.${String(d.getDate()).padStart(2, '0')}`
}

export function AccountPage() {
	const queryClient = useQueryClient()

	const { data: meData } = useQuery({
		queryKey: ['user', 'me'],
		queryFn: getMe,
	})
	const me = meData?.result === 'success' ? meData.detail : null

	// 무료 사용자도 조회한다 (서버가 FREE 구독을 돌려줌). 유료 구독이 만료된 경우를 구분하기 위해
	const { data: subData, isPending: isSubPending } = useQuery({
		queryKey: ['user', 'subscription'],
		queryFn: getMySubscription,
		enabled: !!me,
	})
	const subscription = subData?.result === 'success' ? subData.detail : null
	// 유료 플랜이었지만 만료되어 지금은 무료로 이용 중
	const isExpired =
		!me?.premium && !!subscription && subscription.planType !== 'FREE'

	const [nickname, setNickname] = useState('')

	useEffect(() => {
		if (me?.nickname) setNickname(me.nickname)
	}, [me?.nickname])

	const { mutate: save, isPending } = useMutation({
		mutationFn: (body: Parameters<typeof updateMe>[0]) => updateMe(body),
		onSuccess: (res) => {
			if (res.result === 'success') {
				queryClient.invalidateQueries({ queryKey: ['user', 'me'] })
			}
		},
	})

	const [resendSuccess, setResendSuccess] = useState(false)

	const { mutate: resend, isPending: isResending } = useMutation({
		mutationFn: sendVerificationEmailForMe,
		onSuccess: (res) => {
			if (res.result === 'success') setResendSuccess(true)
		},
	})

	// 탈퇴 요청은 WithdrawDialog로 옮김

	const isDirty = nickname.trim() !== (me?.nickname ?? '')
	const isValid = nickname.trim().length >= 2 && nickname.trim().length <= 12

	return (
		<div className="flex max-w-lg flex-1 flex-col gap-4 ">
			{/* 닉네임 */}
			<Card className="flex flex-col gap-4 p-6 ring-stroke-01">
				<span className="text-sm font-semibold text-pont-01">닉네임</span>
				<div className="flex flex-col gap-1.5">
					<input
						type="text"
						value={nickname}
						onChange={(e) => setNickname(e.target.value)}
						maxLength={12}
						className="rounded-md border border-stroke-01 bg-white px-4 py-3 text-sm text-pont-01 outline-none transition-colors focus:border-pont-01"
					/>
					<span className="text-xs text-pont-grey">
						2~12자 이내로 입력해주세요
					</span>
				</div>
			</Card>

			{/* 플랜 */}
			<Dialog>
				<Card className="flex flex-col gap-4 p-6 ring-stroke-01">
					<span className="text-sm font-semibold text-pont-01">플랜</span>
					{me?.premium ? (
						<div className="flex items-center justify-between">
							<div className="flex items-center gap-2">
								<span className="rounded-full bg-key-01-op px-2.5 py-0.5 text-xs font-semibold text-key-01-b">
									프리미엄
								</span>
								<span className="text-sm text-pont-01">
									{subscription
										? `${PLAN_LABEL[subscription.planType]} 이용 중`
										: '프리미엄 이용 중'}
								</span>
							</div>
							<DialogTrigger className="text-xs text-pont-02 hover:text-pont-01">
								상세 보기
							</DialogTrigger>
						</div>
					) : (
						<div className="flex items-center justify-between gap-3">
							<div className="flex flex-col gap-0.5">
								<span className="text-sm text-pont-02">
									{isExpired ? '구독이 만료됐어요' : '현재 무료 플랜 이용 중'}
								</span>
								{isExpired && subscription?.expiresAt && (
									<span className="text-xs text-pont-02">
										{PLAN_LABEL[subscription.planType]} ·{' '}
										{formatDate(subscription.expiresAt)} 만료
									</span>
								)}
							</div>
							<DialogTrigger className="shrink-0 rounded-md bg-key-01 px-3 py-1.5 text-xs font-semibold text-white hover:bg-key-01-b">
								유료 플랜 보기
							</DialogTrigger>
						</div>
					)}
				</Card>
				<DialogPopup className="max-w-sm rounded-lg bg-white ring-stroke-01">
					<div className="flex flex-col gap-4">
						<DialogTitle className="text-pont-01">
							{me?.premium ? '프리미엄 플랜' : '유료 플랜 안내'}
						</DialogTitle>
						{me?.premium ? (
							subscription ? (
								<div className="flex flex-col gap-3">
									<PlanRow
										label="구독 유형"
										value={PLAN_LABEL[subscription.planType]}
									/>
									<PlanRow
										label="시작일"
										value={
											subscription.startedAt
												? formatDate(subscription.startedAt)
												: '—'
										}
									/>
									{/* 자동 갱신이면 만료일이 곧 다음 갱신일. 만료일이 없으면 기한 없는 구독 */}
									<PlanRow
										label={subscription.autoRenew ? '다음 갱신일' : '만료일'}
										value={
											subscription.expiresAt
												? formatDate(subscription.expiresAt)
												: '기한 없음'
										}
									/>
									<PlanRow
										label="자동 갱신"
										value={subscription.autoRenew ? '켜짐' : '꺼짐'}
									/>
								</div>
							) : (
								<p className="text-sm text-pont-02">
									{isSubPending
										? '구독 정보를 불러오는 중...'
										: '구독 정보를 불러오지 못했어요. 잠시 후 다시 시도해주세요.'}
								</p>
							)
						) : (
							<div className="flex flex-col gap-2">
								{isExpired && subscription?.expiresAt && (
									<p className="text-sm text-pont-01">
										이용하던 {PLAN_LABEL[subscription.planType]}이{' '}
										{formatDate(subscription.expiresAt)}에 만료됐어요.
									</p>
								)}
								{/* todo: 결제 API가 생기면 유료 플랜 안내·구독하기 연결 */}
								<p className="text-sm text-pont-02">
									유료 플랜은 준비 중이에요. 조금만 기다려주세요!
								</p>
							</div>
						)}
						<DialogClose className="w-full rounded-md bg-back-02 py-3 text-sm font-medium text-pont-01 hover:bg-stroke-01">
							닫기
						</DialogClose>
					</div>
				</DialogPopup>
			</Dialog>

			{/* 연동 정보 */}
			<Card className="flex flex-col gap-4 p-6 ring-stroke-01">
				<span className="text-sm font-semibold text-pont-01">로그인 정보</span>
				<div className="flex flex-col gap-3">
					<div className="flex items-center justify-between">
						<span className="text-sm text-pont-02">로그인 방식</span>
						<span className="text-sm font-medium text-pont-01">
							{me?.loginType === 'SOCIAL' && me.provider
								? `${PROVIDER_LABEL[me.provider] ?? me.provider} 소셜 로그인`
								: '이메일 로그인'}
						</span>
					</div>
					{me?.email ? (
						<>
							<div className="flex items-center justify-between">
								<span className="text-sm text-pont-02">이메일</span>
								<span className="text-sm text-pont-01">{me.email}</span>
							</div>
							<div className="flex items-center justify-between">
								<span className="text-sm text-pont-02">이메일 인증</span>
								<div className="flex items-center gap-2">
									{me.emailVerificationStatus === 'VERIFIED' ? (
										<span className="rounded-full bg-key-01-op px-2.5 py-0.5 text-xs font-medium text-key-01-b">
											인증 완료
										</span>
									) : (
										<>
											<span className="rounded-full bg-key-02-op px-2.5 py-0.5 text-xs font-medium text-sub-02">
												{me.emailVerificationStatus === 'NEEDS_REVERIFICATION'
													? '재인증 필요'
													: '미인증'}
											</span>
											{resendSuccess ? (
												<span className="text-xs text-key-01-b">발송됨</span>
											) : (
												<button
													type="button"
													onClick={() => resend()}
													disabled={isResending}
													className="text-xs font-medium text-pont-01 underline-offset-2 hover:underline disabled:opacity-50"
												>
													{isResending ? '발송 중...' : '인증 메일 발송'}
												</button>
											)}
										</>
									)}
								</div>
							</div>
						</>
					) : (
						me?.loginType === 'SOCIAL' && (
							<div className="flex flex-col gap-1 rounded-md bg-key-02-op p-3">
								<span className="text-sm font-medium text-key-02-b">
									이메일이 연결되어 있지 않아요
								</span>
								<span className="text-xs text-pont-02">
									소셜 계정에 이메일 정보가 없어 일부 기능이 제한될 수 있어요.
								</span>
							</div>
						)
					)}
					{me?.createdAt && (
						<div className="flex items-center justify-between">
							<span className="text-sm text-pont-02">가입일</span>
							<span className="text-sm text-pont-01">
								{formatDate(me.createdAt)}
							</span>
						</div>
					)}
				</div>
			</Card>

			{/* 탈퇴: Figma 회원탈퇴 시안대로 붙잡는 화면 → 확인 두 단계 */}
			<WithdrawDialog nickname={me?.nickname} />

			{/* 저장 버튼 */}
			<button
				type="button"
				onClick={() => save({ nickname: nickname.trim() })}
				disabled={!isDirty || !isValid || isPending}
				className="w-full rounded-md bg-key-01 py-3.5 text-sm font-semibold text-white transition-colors hover:bg-key-01-b disabled:bg-back-02 disabled:text-pont-grey"
			>
				{isPending ? '저장 중...' : '저장'}
			</button>
		</div>
	)
}

function PlanRow({ label, value }: { label: string; value: string }) {
	return (
		<div className="flex items-center justify-between">
			<span className="text-sm text-pont-02">{label}</span>
			<span className="text-sm font-medium text-pont-01">{value}</span>
		</div>
	)
}
