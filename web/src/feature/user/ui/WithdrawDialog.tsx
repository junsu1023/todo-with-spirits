import { useMutation, useQueryClient } from '@tanstack/react-query'
import { useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { toast } from 'sonner'
import { useAuthStore } from '@/feature/auth/model/authStore'
import withdrawSpiritImage from '@/shared/assets/withdraw-spirit.png'
import { ROUTES } from '@/shared/routes'
import {
  Dialog,
  DialogClose,
  DialogPopup,
  DialogTitle,
  DialogTrigger,
} from '@/shared/ui/dialog'
import { deleteMe } from '../api/mutate'

// 디자인 리뉴얼(Figma OOW 회원탈퇴): 붙잡는 화면 → '정말 떠나시는 건가요?' 확인 → 탈퇴
// 모바일은 전체 화면이지만 웹은 모달 두 단계로 보여준다
type Step = 'retain' | 'confirm'

const PRIMARY_BUTTON =
  'flex-1 rounded-md bg-pont-01 py-3 text-sm font-medium text-white transition-opacity hover:opacity-90 disabled:opacity-50'
const SECONDARY_BUTTON =
  'flex-1 rounded-md bg-back-02 py-3 text-sm font-medium text-pont-01 transition-colors hover:bg-stroke-01'

export function WithdrawDialog({ nickname }: { nickname?: string | null }) {
  const [open, setOpen] = useState(false)
  const [step, setStep] = useState<Step>('retain')
  const queryClient = useQueryClient()
  const navigate = useNavigate()
  const clearAuth = useAuthStore((s) => s.clearAuth)

  const { mutate: withdraw, isPending } = useMutation({
    mutationFn: deleteMe,
    onSuccess: () => {
      clearAuth()
      queryClient.clear()
      navigate(ROUTES.LOGIN, { replace: true })
    },
    onError: () => toast.error('탈퇴에 실패했어요. 잠시 후 다시 시도해주세요.'),
  })

  const handleOpenChange = (next: boolean) => {
    if (next) setStep('retain')
    setOpen(next)
  }

  return (
    <Dialog open={open} onOpenChange={handleOpenChange}>
      <DialogTrigger className="self-start text-xs text-pont-grey underline-offset-2 transition-colors hover:text-pont-02 hover:underline">
        회원탈퇴
      </DialogTrigger>
      <DialogPopup className="max-w-sm rounded-lg bg-white ring-stroke-01">
        {step === 'retain' ? (
          <div className="flex flex-col items-center gap-6 pt-2">
            <DialogTitle className="text-base font-medium text-pont-01">
              회원탈퇴
            </DialogTitle>
            <img
              src={withdrawSpiritImage}
              alt=""
              className="h-48 w-48 object-contain"
            />
            <div className="flex flex-col items-center gap-2 text-center">
              <p className="text-lg font-medium leading-snug text-pont-01">
                {nickname ? `${nickname}님,` : '잠깐만요,'}
                <br />
                벌써 헤어지기엔 너무 아쉬워요...
              </p>
              <p className="text-xs text-pont-grey">
                계정은 그대로 두고 편하게 쉬다 오시는 건 어떠세요?
              </p>
            </div>
            <div className="flex w-full gap-2">
              <DialogClose className={SECONDARY_BUTTON}>
                더 머무르기
              </DialogClose>
              <button
                type="button"
                onClick={() => setStep('confirm')}
                className={PRIMARY_BUTTON}
              >
                탈퇴하기
              </button>
            </div>
          </div>
        ) : (
          <div className="flex flex-col gap-5">
            <div className="flex flex-col items-center gap-2 text-center">
              <DialogTitle className="text-base font-medium text-pont-01">
                정말 떠나시는 건가요?
              </DialogTitle>
              <p className="text-sm leading-relaxed text-pont-02">
                탈퇴 시 소중하게 키운 기록과 재화가
                <br />
                모두 사라져 복구할 수 없어요.
              </p>
            </div>
            <div className="flex gap-2">
              <button
                type="button"
                onClick={() => setStep('retain')}
                className={SECONDARY_BUTTON}
              >
                취소
              </button>
              <button
                type="button"
                onClick={() => withdraw()}
                disabled={isPending}
                className={PRIMARY_BUTTON}
              >
                {isPending ? '처리 중...' : '탈퇴'}
              </button>
            </div>
          </div>
        )}
      </DialogPopup>
    </Dialog>
  )
}
