import { zodResolver } from '@hookform/resolvers/zod'
import { useMutation } from '@tanstack/react-query'
import { useForm } from 'react-hook-form'
import { useNavigate } from 'react-router-dom'
import { toast } from 'sonner'
import { sendEmailVerificationApi } from '@/feature/auth/api/mutate'
import { checkEmailApi } from '@/feature/auth/api/query'
import {
	PASSWORD_HINT,
	type SignupFormValues,
	signupSchema,
} from '@/feature/auth/model/signupSchema'
import { Button } from '@/shared/ui/button'
import {
	ClearableInput,
	FIELD_TOKEN_CLASS,
} from '@/shared/ui/clearable-input'
import { PasswordInput } from '@/shared/ui/password-input'

interface Props {
	onVerificationSent: (email: string, password: string) => void
}

export function CredentialsStep({ onVerificationSent }: Props) {
	const navigate = useNavigate()

	const {
		register,
		handleSubmit,
		setError,
		getValues,
		trigger,
		watch,
		setValue,
		formState: { errors },
	} = useForm<SignupFormValues>({ resolver: zodResolver(signupSchema) })

	const [email, password, passwordConfirm] = watch([
		'email',
		'password',
		'passwordConfirm',
	])
	const clearField = (name: keyof SignupFormValues) => setValue(name, '')

	const handleEmailBlur = async () => {
		const valid = await trigger('email')
		if (!valid) return
		try {
			const res = await checkEmailApi(getValues('email'))
			if (res.result !== 'success' || !res.detail.registered) return
			const provider = res.detail.provider
			setError('email', {
				message:
					provider === 'KAKAO'
						? '이미 카카오 계정으로 가입된 이메일입니다.'
						: provider === 'GOOGLE'
							? '이미 구글 계정으로 가입된 이메일입니다.'
							: '이미 사용 중인 이메일입니다.',
			})
		} catch {
			// blur 검증 실패 시 스킵
		}
	}

	const { mutate, isPending } = useMutation({
		mutationFn: async ({
			email,
			password,
		}: {
			email: string
			password: string
		}) => {
			const checkRes = await checkEmailApi(email)
			if (checkRes.result === 'success' && checkRes.detail.registered) {
				throw Object.assign(new Error('duplicate'), {
					provider: checkRes.detail.provider,
				})
			}
			const sendRes = await sendEmailVerificationApi(email)
			if (sendRes.result !== 'success') throw new Error('send_failed')
			return { email, password }
		},
		onSuccess: ({ email, password }) => onVerificationSent(email, password),
		onError: (err: Error & { provider?: string | null }) => {
			if (err.message === 'duplicate') {
				setError('email', {
					message:
						err.provider === 'KAKAO'
							? '이미 카카오 계정으로 가입된 이메일입니다.'
							: err.provider === 'GOOGLE'
								? '이미 구글 계정으로 가입된 이메일입니다.'
								: '이미 사용 중인 이메일입니다.',
				})
			} else {
				toast.error('인증 메일 발송에 실패했어요. 잠시 후 다시 시도해주세요.')
			}
		},
	})

	const onSubmit = ({ passwordConfirm: _, ...values }: SignupFormValues) =>
		mutate(values)

	// 디자인 리뉴얼: 레이아웃은 웹(가운데 카드) 유지, 색·아이콘·문구는 Figma OOW 시안
	return (
		<div className="flex flex-col gap-8">
			<div className="flex flex-col gap-1">
				<h1 className="text-2xl font-bold text-pont-01">회원가입</h1>
				<p className="text-sm text-pont-02">
					Todo with Spirits와 함께 시작해요
				</p>
			</div>

			<form onSubmit={handleSubmit(onSubmit)} className="flex flex-col gap-5">
				<div className="flex flex-col gap-1.5">
					<label htmlFor="email" className="text-sm font-medium text-pont-02">
						이메일
					</label>
					<ClearableInput
						id="email"
						type="email"
						placeholder="example@email.com"
						aria-invalid={!!errors.email}
						onClear={email ? () => clearField('email') : undefined}
						{...register('email', { onBlur: handleEmailBlur })}
					/>
					{errors.email && (
						<p className="text-xs text-sub-02">{errors.email.message}</p>
					)}
				</div>

				<div className="flex flex-col gap-1.5">
					<label
						htmlFor="password"
						className="text-sm font-medium text-pont-02"
					>
						비밀번호
					</label>
					<PasswordInput
						id="password"
						placeholder="비밀번호를 입력해주세요."
						aria-invalid={!!errors.password}
						className={FIELD_TOKEN_CLASS}
						iconClassName="text-pont-01"
						onClear={password ? () => clearField('password') : undefined}
						{...register('password')}
					/>
					{/* 안내 문구는 항상 보여주고, 규칙에 안 맞으면 빨간색 (Figma 시안) */}
					<p
						className={`text-xs ${errors.password ? 'text-sub-02' : 'text-pont-grey'}`}
					>
						{PASSWORD_HINT}
					</p>

					{/* 비밀번호 확인: 시안에는 라벨 없이 비밀번호 바로 아래에 붙는다 */}
					<PasswordInput
						id="passwordConfirm"
						placeholder="비밀번호 확인"
						aria-label="비밀번호 확인"
						aria-invalid={!!errors.passwordConfirm}
						className={FIELD_TOKEN_CLASS}
						iconClassName="text-pont-01"
						onClear={
							passwordConfirm ? () => clearField('passwordConfirm') : undefined
						}
						{...register('passwordConfirm')}
					/>
					{errors.passwordConfirm && (
						<p className="text-xs text-sub-02">
							{errors.passwordConfirm.message}
						</p>
					)}
				</div>

				{/* 세 칸을 모두 입력해야 활성화 (Figma 시안). 버튼을 누르면 인증 메일을 보낸다 */}
				<Button
					type="submit"
					size="lg"
					className="mt-2 h-12 w-full rounded-md bg-key-01 text-white hover:bg-key-01-b disabled:bg-back-02 disabled:text-pont-grey disabled:opacity-100"
					disabled={isPending || !email || !password || !passwordConfirm}
				>
					{isPending ? '발송 중...' : '다음'}
				</Button>
			</form>

			<p className="text-center text-xs text-pont-grey">
				이미 계정이 있으신가요?{' '}
				<button
					type="button"
					onClick={() => navigate('/login')}
					className="font-medium text-pont-01 underline-offset-2 hover:underline"
				>
					로그인하기
				</button>
			</p>
		</div>
	)
}
