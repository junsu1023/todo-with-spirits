import { useMutation } from '@tanstack/react-query'
import { useCallback, useEffect, useRef, useState } from 'react'
import { toast } from 'sonner'
import {
	loginApi,
	sendEmailVerificationApi,
	signupApi,
	verifyEmailCodeApi,
} from '@/feature/auth/api/mutate'
import type { loginResponse } from '@/feature/auth/model/type'
import { Button } from '@/shared/ui/button'
import { ClearableInput } from '@/shared/ui/clearable-input'

const TIMER_SECONDS = 5 * 60

interface Props {
	email: string
	password: string
	onSuccess: (auth: loginResponse) => void
	onBack: () => void
	onTimeout: () => void
}

export function VerificationStep({
	email,
	password,
	onSuccess,
	onBack,
	onTimeout,
}: Props) {
	const [code, setCode] = useState('')
	const [codeError, setCodeError] = useState('')
	const [remaining, setRemaining] = useState(TIMER_SECONDS)

	const timerRef = useRef<ReturnType<typeof setInterval> | null>(null)
	const onTimeoutRef = useRef(onTimeout)
	useEffect(() => {
		onTimeoutRef.current = onTimeout
	}, [onTimeout])

	const startTimer = useCallback(() => {
		if (timerRef.current) clearInterval(timerRef.current)
		setRemaining(TIMER_SECONDS)
		timerRef.current = setInterval(() => {
			setRemaining((prev) => {
				if (prev <= 1) {
					if (timerRef.current) clearInterval(timerRef.current)
					timerRef.current = null
					toast.error('인증 시간이 초과됐어요. 다시 시도해주세요.')
					onTimeoutRef.current()
					return 0
				}
				return prev - 1
			})
		}, 1000)
	}, [])

	useEffect(() => {
		startTimer()
		return () => {
			if (timerRef.current) clearInterval(timerRef.current)
		}
	}, [startTimer])

	const { mutate: verify, isPending } = useMutation({
		mutationFn: async () => {
			// 서버는 6자리 문자열(\d{6})로 받는다. 숫자로 바꾸면 0으로 시작하는 코드의 앞자리 0이 사라진다
			const trimmedCode = code.trim()
			if (!/^\d{6}$/.test(trimmedCode)) throw new Error('invalid_code')

			const verifyRes = await verifyEmailCodeApi({ email, code: trimmedCode })
			if (verifyRes.result !== 'success') throw new Error('wrong_code')

			const signupRes = await signupApi({ email, password })
			if (signupRes.result !== 'success') throw new Error('signup_failed')

			const loginRes = await loginApi({ email, password })
			if (loginRes.result !== 'success') throw new Error('login_failed')

			return loginRes.detail
		},
		onSuccess: (auth) => {
			if (timerRef.current) {
				clearInterval(timerRef.current)
				timerRef.current = null
			}
			onSuccess(auth)
		},
		onError: (err: Error) => {
			if (err.message === 'invalid_code' || err.message === 'wrong_code') {
				setCodeError('인증번호가 일치하지 않습니다.')
			} else {
				toast.error('인증에 실패했어요. 잠시 후 다시 시도해주세요.')
			}
		},
	})

	const handleResend = async () => {
		try {
			const res = await sendEmailVerificationApi(email)
			if (res.result === 'success') {
				setCode('')
				setCodeError('')
				startTimer()
				toast.success('인증 메일을 다시 보냈어요.')
			}
		} catch {
			toast.error('재발송에 실패했어요.')
		}
	}

	const minutes = Math.floor(remaining / 60)
	const seconds = remaining % 60

	// 디자인 리뉴얼: 레이아웃은 웹(가운데 카드) 유지, 색·아이콘·문구는 Figma OOW 시안
	return (
		<div className="flex flex-col gap-8">
			<div className="flex flex-col gap-1">
				<h1 className="text-2xl font-bold text-pont-01">
					인증번호를 입력해주세요.
				</h1>
				<p className="text-sm text-pont-grey">
					<span className="text-key-02-b">{email}</span> 으로
					<br />
					발송된 인증번호 6자리를 입력해주세요.
				</p>
			</div>

			<div className="flex flex-col gap-5">
				<div className="flex flex-col gap-1.5">
					<ClearableInput
						id="code"
						type="text"
						inputMode="numeric"
						placeholder="인증번호"
						aria-label="인증번호"
						value={code}
						onChange={(e) => {
							setCode(e.target.value)
							setCodeError('')
						}}
						aria-invalid={!!codeError}
						onClear={
							code
								? () => {
										setCode('')
										setCodeError('')
									}
								: undefined
						}
						trailing={
							// 시안: 입력 전에는 연두색, 입력 중에는 분홍색 타이머
							<span
								className={`text-sm tabular-nums ${code ? 'text-key-02-b' : 'text-key-01-b'}`}
							>
								{String(minutes).padStart(2, '0')}:
								{String(seconds).padStart(2, '0')}
							</span>
						}
					/>
					{codeError && <p className="text-xs text-sub-02">{codeError}</p>}
				</div>

				<Button
					size="lg"
					className="h-12 w-full rounded-md bg-key-01 text-white hover:bg-key-01-b disabled:bg-back-02 disabled:text-pont-grey disabled:opacity-100"
					disabled={!code || isPending}
					onClick={() => verify()}
				>
					{isPending ? '확인 중...' : '확인'}
				</Button>

				<div className="flex flex-col items-center gap-0.5 text-xs text-pont-grey">
					<p>이메일을 받지 못하셨나요?</p>
					<p>
						스팸 편지함 확인 또는{' '}
						<button
							type="button"
							className="font-semibold text-pont-01 underline-offset-2 hover:underline"
							onClick={handleResend}
						>
							인증 메일 다시 보내기
						</button>
					</p>
				</div>

				<button
					type="button"
					className="text-xs text-pont-02 underline-offset-2 hover:underline"
					onClick={() => {
						if (timerRef.current) clearInterval(timerRef.current)
						onBack()
					}}
				>
					← 이메일 변경
				</button>
			</div>
		</div>
	)
}
