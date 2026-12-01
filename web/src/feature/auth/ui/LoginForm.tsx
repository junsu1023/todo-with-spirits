import { zodResolver } from '@hookform/resolvers/zod'
import { useMutation } from '@tanstack/react-query'
import { useState } from 'react'
import { useForm } from 'react-hook-form'
import { toast } from 'sonner'
import { Button } from '@/shared/ui/button'
import { ClearableInput, FIELD_TOKEN_CLASS } from '@/shared/ui/clearable-input'
import { Dialog, DialogClose, DialogPopup, DialogTitle } from '@/shared/ui/dialog'
import { PasswordInput } from '@/shared/ui/password-input'
import { loginApi } from '../api/mutate'
import { useAuthStore } from '../model/authStore'
import { type LoginFormValues, loginSchema } from '../model/loginSchema'

export function LoginForm() {
  const setAuth = useAuthStore((state) => state.setAuth)
  // 이메일·비밀번호가 틀렸을 때 띄우는 실패 모달 (Figma 시안, 이전: 토스트)
  const [isFailOpen, setIsFailOpen] = useState(false)

  const {
    register,
    handleSubmit,
    watch,
    setValue,
    formState: { errors },
  } = useForm<LoginFormValues>({
    resolver: zodResolver(loginSchema),
  })

  const email = watch('email')
  const password = watch('password')
  const clearField = (name: keyof LoginFormValues) =>
    setValue(name, '', { shouldValidate: false })

  const { mutate, isPending } = useMutation({
    mutationFn: loginApi,
    onSuccess: (res) => {
      if (res.result === 'success') {
        setAuth(res.detail)
      } else {
        const message = res.detail.description[0]?.message
        if (message?.includes('credentials') || res.detail.errorCode === 'UNAUTHORIZED') {
          setIsFailOpen(true)
        } else {
          toast.error(message ?? '로그인에 실패했습니다.')
        }
      }
    },
    onError: () => {
      toast.error('로그인에 실패했습니다. 잠시 후 다시 시도해주세요.')
    },
  })

  const onSubmit = (values: LoginFormValues) => {
    mutate(values)
  }

  return (
    <form
      onSubmit={handleSubmit(onSubmit)}
      className="flex flex-col gap-5 w-full"
    >
      {/* 이메일 */}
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
          {...register('email')}
        />
        {errors.email && (
          <p className="text-xs text-sub-02">{errors.email.message}</p>
        )}
      </div>

      {/* 비밀번호 */}
      <div className="flex flex-col gap-1.5">
        <label htmlFor="password" className="text-sm font-medium text-pont-02">
          비밀번호
        </label>
        <PasswordInput
          id="password"
          placeholder="비밀번호를 입력해주세요"
          aria-invalid={!!errors.password}
          className={FIELD_TOKEN_CLASS}
          iconClassName="text-pont-01"
          onClear={password ? () => clearField('password') : undefined}
          {...register('password')}
        />
        {errors.password && (
          <p className="text-xs text-sub-02">{errors.password.message}</p>
        )}
      </div>

      {/* 제출: 이메일·비밀번호를 모두 입력해야 활성화 (Figma 시안) */}
      <Button
        type="submit"
        size="lg"
        className="mt-2 h-12 w-full rounded-md bg-key-01 text-white hover:bg-key-01-b disabled:bg-back-02 disabled:text-pont-grey disabled:opacity-100"
        disabled={isPending || !email || !password}
      >
        {isPending ? '로그인 중...' : '로그인'}
      </Button>

      {/* 비밀번호 찾기: 서버에 비밀번호 재설정 API가 없어 안내만 띄운다
          todo: API가 생기면 비밀번호 찾기 화면 연결 */}
      <button
        type="button"
        onClick={() => toast.info('비밀번호 찾기는 준비 중이에요.')}
        className="-mt-2 self-center text-sm text-pont-01 hover:underline"
      >
        비밀번호 찾기
      </button>

      {/* 로그인 실패 모달 */}
      <Dialog open={isFailOpen} onOpenChange={setIsFailOpen}>
        <DialogPopup className="flex max-w-xs flex-col items-center gap-2 rounded-lg p-4 ring-stroke-01">
          <DialogTitle className="text-base font-semibold text-pont-01">
            로그인에 실패했습니다.
          </DialogTitle>
          <p className="text-center text-xs text-pont-01">
            이메일의 가입 이력이 존재하지 않거나
            <br />
            비밀번호가 잘못되었습니다.
          </p>
          <DialogClose className="mt-2 w-full rounded-md bg-key-01 py-2.5 text-sm font-semibold text-white transition-colors hover:bg-key-01-b">
            확인
          </DialogClose>
        </DialogPopup>
      </Dialog>
    </form>
  )
}
