import { X } from 'lucide-react'
import type { ComponentProps, ReactNode } from 'react'
import { cn } from '@/lib/utils'
import { Input } from './input'

// 디자인 리뉴얼(Figma OOW 토큰) 입력창 스타일. PasswordInput에도 className으로 넘겨 같이 쓴다
// todo: 리뉴얼이 끝나면 shared/ui/input 기본 스타일로 옮기기
export const FIELD_TOKEN_CLASS =
  'h-11 rounded-md border-stroke-01 bg-white px-3 text-pont-01 placeholder:text-pont-grey focus-visible:border-pont-01 focus-visible:ring-0 aria-invalid:border-sub-02 aria-invalid:ring-0'

interface ClearableInputProps extends ComponentProps<'input'> {
  // 넘기면 오른쪽에 지우기(X) 버튼을 보여준다. 값이 있을 때만 넘기면 된다
  onClear?: () => void
  // X 버튼 오른쪽에 붙는 내용 (예: 인증 타이머)
  trailing?: ReactNode
}

export function ClearableInput({
  className,
  onClear,
  trailing,
  ...props
}: ClearableInputProps) {
  return (
    <div className="relative">
      <Input
        className={cn(
          FIELD_TOKEN_CLASS,
          onClear && 'pr-9',
          trailing && 'pr-24',
          className,
        )}
        {...props}
      />
      {(onClear || trailing) && (
        <div className="absolute right-3 top-1/2 flex -translate-y-1/2 items-center gap-2 text-pont-01">
          {onClear && (
            <button
              type="button"
              onClick={onClear}
              className="hover:opacity-70"
              tabIndex={-1}
              aria-label="입력 지우기"
            >
              <X size={16} />
            </button>
          )}
          {trailing}
        </div>
      )}
    </div>
  )
}
