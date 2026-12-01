import { Eye, EyeOff, X } from 'lucide-react'
import { forwardRef, useState } from 'react'
import { cn } from '@/lib/utils'

interface PasswordInputProps extends React.ComponentProps<'input'> {
	// 넘기면 오른쪽에 지우기(X) 버튼을 보여준다. 값이 있을 때만 넘기면 된다
	onClear?: () => void
	// 눈·X 아이콘 색
	iconClassName?: string
}

const PasswordInput = forwardRef<HTMLInputElement, PasswordInputProps>(
	({ className, onClear, iconClassName, ...props }, ref) => {
		const [show, setShow] = useState(false)

		return (
			<div className="relative">
				<input
					ref={ref}
					type={show ? 'text' : 'password'}
					data-slot="input"
					className={cn(
						'h-8 w-full min-w-0 rounded-lg border border-input bg-transparent px-2.5 py-1 pr-9 text-base transition-colors outline-none placeholder:text-muted-foreground focus-visible:border-ring focus-visible:ring-3 focus-visible:ring-ring/50 disabled:pointer-events-none disabled:cursor-not-allowed disabled:opacity-50 aria-invalid:border-destructive aria-invalid:ring-3 aria-invalid:ring-destructive/20 md:text-sm',
						onClear && 'pr-16',
						className,
					)}
					{...props}
				/>
				<div
					className={cn(
						'absolute right-2.5 top-1/2 flex -translate-y-1/2 items-center gap-2 text-gray-400',
						iconClassName,
					)}
				>
					<button
						type="button"
						onClick={() => setShow((v) => !v)}
						className="hover:opacity-70"
						tabIndex={-1}
						aria-label={show ? '비밀번호 숨기기' : '비밀번호 보기'}
					>
						{/* 디자인 리뉴얼(Figma OOW): 아이콘이 현재 상태를 보여준다 (가림 = EyeOff, 보임 = Eye) */}
						{show ? <Eye size={16} /> : <EyeOff size={16} />}
					</button>
					{onClear && (
						<button
							type="button"
							onClick={onClear}
							className="hover:opacity-70"
							tabIndex={-1}
							aria-label="비밀번호 지우기"
						>
							<X size={16} />
						</button>
					)}
				</div>
			</div>
		)
	},
)

PasswordInput.displayName = 'PasswordInput'

export { PasswordInput }
