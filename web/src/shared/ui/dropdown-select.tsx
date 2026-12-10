import { ChevronsUpDown } from 'lucide-react'
import { useState } from 'react'
import { Popover, PopoverContent, PopoverTrigger } from './popover'

interface DropdownSelectProps {
  options: string[]
  value: string
  onChange: (value: string) => void
  className?: string
}

// 디자인 리뉴얼(Figma OOW): 값 pont-01, 선택한 항목 key-02-b (이전: 회색 + #B286FD)
export function DropdownSelect({
  options,
  value,
  onChange,
  className,
}: DropdownSelectProps) {
  const [open, setOpen] = useState(false)

  return (
    <Popover open={open} onOpenChange={setOpen}>
      <PopoverTrigger
        className={`flex items-center gap-1 text-sm text-pont-01 hover:opacity-70 ${className ?? ''}`}
      >
        <span>{value}</span>
        <ChevronsUpDown size={13} className="text-pont-01" />
      </PopoverTrigger>
      <PopoverContent
        side="bottom"
        align="end"
        className="w-auto min-w-24 overflow-hidden bg-white p-0 ring-stroke-01"
      >
        {options.map((option, i) => (
          <div key={option}>
            {i > 0 && <div className="h-px bg-stroke-01" />}
            <button
              type="button"
              onClick={() => {
                onChange(option)
                setOpen(false)
              }}
              className={`w-full whitespace-nowrap px-4 py-2.5 text-center text-sm transition-colors hover:bg-back-01 ${
                option === value ? 'font-medium text-key-02-b' : 'text-pont-01'
              }`}
            >
              {option}
            </button>
          </div>
        ))}
      </PopoverContent>
    </Popover>
  )
}
