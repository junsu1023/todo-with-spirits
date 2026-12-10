import {
  CalendarDays,
  Clock,
  // 카테고리·공개 상태 행이 빠지면서 사용 안 함
  // LayoutList,
  // Lock,
  Repeat,
  Star,
  X,
} from 'lucide-react'
import { useState } from 'react'
import { calcDday } from '@/shared/lib/dday'
import { DropdownSelect } from '@/shared/ui/dropdown-select'
import { MiniCalendar } from '@/shared/ui/mini-calendar'
import { TimeWheelPicker } from '@/shared/ui/time-wheel-picker'
import { ToggleSwitch } from '@/shared/ui/toggle-switch'
import type { DayOfWeek, ItemType, PlanItem } from '../model/type'
import {
  Checkbox,
  FormCard,
  FormRow,
  formatDateLabel as formatPickerDate,
  formatTimeLabel,
  labelToRepeatType,
  MonthDayPicker,
  REPEAT_LABEL,
  REPEAT_LABELS,
  WeekdayPicker,
} from './TaskFormParts'

// 요일 선택·토글·체크박스·행은 TaskFormParts와 shared/ui로 옮김 (디자인 리뉴얼, 오늘 화면과 같은 부품)

// 카테고리·공개 상태·메모는 할 일 API에서 제거됨 (entity/task/model/type.ts 참고)
// todo: 백엔드에서 다시 제공하면 주석 해제
// const CATEGORY_OPTIONS = [
// 	'없음',
// 	'업무/커리어',
// 	'인간관계/약속',
// 	'자기계발',
// 	'건강',
// 	'취미',
// ]
// const PUBLIC_OPTIONS = ['비공개', '공개']

function formatDateLabel(date: string, time?: string): string {
  const d = new Date(date)
  const weekdays = ['일', '월', '화', '수', '목', '금', '토']
  const y = String(d.getFullYear()).slice(2)
  const m = String(d.getMonth() + 1).padStart(2, '0')
  const day = String(d.getDate()).padStart(2, '0')
  const wd = weekdays[d.getDay()]
  const base = `${y}. ${m}. ${day} (${wd})`
  if (time) {
    const [h, min] = time.split(':').map(Number)
    const period = h >= 12 ? 'PM' : 'AM'
    const h12 = h > 12 ? h - 12 : h === 0 ? 12 : h
    return `${base} ${period} ${String(h12).padStart(2, '0')}:${String(min).padStart(2, '0')}`
  }
  return base
}

interface PlanItemFormProps {
  item: PlanItem
  onSave: (updated: PlanItem) => void
  onCancel: () => void
  mode?: 'create' | 'edit'
}

function todayStr() {
  const d = new Date()
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`
}

function nowTimeStr() {
  const d = new Date()
  return `${String(d.getHours()).padStart(2, '0')}:${String(d.getMinutes()).padStart(2, '0')}`
}

export function PlanItemForm({
  item,
  onSave,
  onCancel,
  mode = 'edit',
}: PlanItemFormProps) {
  const isCreate = mode === 'create'
  const [title, setTitle] = useState(item.title)
  const [type, setType] = useState<ItemType>(item.type)
  const [starred, setStarred] = useState(item.starred)
  const [date, setDate] = useState(
    () => item.date ?? (isCreate ? todayStr() : ''),
  )
  const [timeEnabled, setTimeEnabled] = useState(!!item.time)
  const [time, setTime] = useState(
    () => item.time ?? (isCreate ? nowTimeStr() : ''),
  )
  const [repeatType, setRepeatType] = useState<'DAILY' | 'WEEKLY' | 'MONTHLY'>(
    item.repeatType ?? 'DAILY',
  )
  const [repeatDaysOfWeek, setRepeatDaysOfWeek] = useState<DayOfWeek[]>(
    (item.repeatDaysOfWeek as DayOfWeek[]) ?? [],
  )
  const [repeatDaysOfMonth, setRepeatDaysOfMonth] = useState<number[]>(
    item.repeatDaysOfMonth ?? [],
  )
  const [excludeHolidays, setExcludeHolidays] = useState(
    item.excludeHolidays ?? false,
  )
  // 카테고리·공개 상태·메모는 API에서 제거됨
  // const [category, setCategory] = useState(item.category ?? '없음')
  // const [isPublic, setIsPublic] = useState(item.isPublic ? '공개' : '비공개')
  // const [memo, setMemo] = useState(item.memo ?? '')

  const isRoutine = type === 'routine'
  // 날짜 달력·시간 휠 중 펼친 것 (Figma: 행을 누르면 아래로 펼쳐진다)
  const [openPicker, setOpenPicker] = useState<'date' | 'time' | null>(null)
  const togglePicker = (picker: 'date' | 'time') =>
    setOpenPicker((prev) => (prev === picker ? null : picker))

  const toggleDay = (day: DayOfWeek) => {
    setRepeatDaysOfWeek((prev) =>
      prev.includes(day) ? prev.filter((d) => d !== day) : [...prev, day],
    )
  }

  const toggleDate = (d: number) => {
    setRepeatDaysOfMonth((prev) =>
      prev.includes(d) ? prev.filter((n) => n !== d) : [...prev, d],
    )
  }

  const handleSave = () => {
    if (!title.trim()) return
    if (!isRoutine && !date) return
    if (isRoutine && repeatType === 'WEEKLY' && repeatDaysOfWeek.length === 0)
      return
    if (isRoutine && repeatType === 'MONTHLY' && repeatDaysOfMonth.length === 0)
      return
    const resolvedTime = timeEnabled && time ? time : undefined
    onSave({
      ...item,
      title,
      type,
      starred,
      date: isRoutine ? undefined : date || undefined,
      time: isRoutine ? undefined : resolvedTime,
      dateLabel:
        !isRoutine && date
          ? formatDateLabel(date, resolvedTime)
          : item.dateLabel,
      dday: !isRoutine && date ? calcDday(date) : item.dday,
      repeatType: isRoutine ? repeatType : undefined,
      repeatDaysOfWeek:
        isRoutine && repeatType === 'WEEKLY' ? repeatDaysOfWeek : undefined,
      repeatDaysOfMonth:
        isRoutine && repeatType === 'MONTHLY' ? repeatDaysOfMonth : undefined,
      excludeHolidays: isRoutine ? excludeHolidays : undefined,
      // category,
      // isPublic: isPublic === '공개',
      // memo: memo.trim() || undefined,
      // tags: category !== '없음' ? [category] : [],
    })
  }

  // 디자인 리뉴얼: 레이아웃(헤더·타입 탭·저장 버튼)은 웹 유지, 행·입력은 Figma 일정 추가 시안
  return (
    <div className="flex min-h-0 flex-1 flex-col gap-5 overflow-y-auto">
      {/* 헤더 */}
      <div className="flex items-center justify-between">
        <button
          type="button"
          onClick={onCancel}
          className="flex h-8 w-8 items-center justify-center rounded-full text-pont-02 hover:bg-back-02"
          aria-label="닫기"
        >
          <X size={18} />
        </button>
        <span className="text-base font-semibold text-pont-01">
          {mode === 'create' ? '일정 추가' : '일정 수정'}
        </span>
        <div className="w-8" />
      </div>

      {/* 제목 */}
      <input
        type="text"
        value={title}
        onChange={(e) => setTitle(e.target.value)}
        placeholder="일정 입력"
        className="border-b border-pont-02 pb-2 text-xl font-medium text-pont-01 outline-none placeholder:text-pont-grey focus:border-pont-01"
      />

      {/* 타입 탭 */}
      <div className="flex gap-2">
        {(['todo', 'routine'] as ItemType[]).map((t) => (
          // 수정 중에는 할 일↔루틴을 바꿀 수 없다 (다른 탭 비활성화)
          // todo: 할 일↔루틴 전환이 필요하면 repeatType만 바꿔 PATCH api/task/{taskId}로 보낼 수 있음 (화면 흐름 정한 뒤 지원)
          <button
            key={t}
            type="button"
            onClick={() => setType(t)}
            disabled={!isCreate && t !== type}
            className={`rounded-full border px-4 py-1.5 text-sm font-medium transition-colors disabled:cursor-not-allowed disabled:opacity-40 ${
              type === t
                ? 'border-key-01 bg-key-01 text-white'
                : 'border-stroke-01 bg-white text-pont-02 hover:text-pont-01'
            }`}
          >
            {t === 'todo' ? 'To do' : '루틴'}
          </button>
        ))}
      </div>

      {/* 중요 (Figma: 따로 떨어진 카드, 할 일·루틴 공통) */}
      <FormCard>
        <FormRow icon={Star} label="중요" last>
          <Checkbox
            checked={starred}
            onChange={() => setStarred((s) => !s)}
            aria-label="중요"
          />
        </FormRow>
      </FormCard>

      {/* 설정 행들 */}
      <FormCard>
        {isRoutine ? (
          <>
            {/* 반복: Figma 셀렉트. 루틴이라 '없음'(할 일)은 빼고 매일·매주·매월만 */}
            <FormRow icon={Repeat} label="반복" last={repeatType === 'DAILY'}>
              <DropdownSelect
                options={REPEAT_LABELS}
                value={REPEAT_LABEL[repeatType]}
                onChange={(label) => setRepeatType(labelToRepeatType(label))}
              />
            </FormRow>

            {/* 요일 선택 (매주) */}
            {repeatType === 'WEEKLY' && (
              <div className="py-3">
                <WeekdayPicker value={repeatDaysOfWeek} onToggle={toggleDay} />
              </div>
            )}

            {/* 날짜 선택 (매월) */}
            {repeatType === 'MONTHLY' && (
              <div className="py-3">
                <MonthDayPicker
                  value={repeatDaysOfMonth}
                  onToggle={toggleDate}
                />
              </div>
            )}

            {/* 카테고리·공개 상태는 API에서 제거됨
						<FormRow icon={<LayoutList size={16} />} label="카테고리">
							<DropdownSelect
								options={CATEGORY_OPTIONS}
								value={category}
								onChange={setCategory}
							/>
						</FormRow>

						<FormRow icon={<Lock size={16} />} label="공개 상태" last>
							<DropdownSelect
								options={PUBLIC_OPTIONS}
								value={isPublic}
								onChange={setIsPublic}
							/>
						</FormRow>
						*/}
          </>
        ) : (
          <>
            <FormRow
              icon={CalendarDays}
              label="날짜"
              last={openPicker === 'date'}
            >
              <button
                type="button"
                onClick={() => togglePicker('date')}
                className={`text-sm hover:opacity-70 ${date ? 'text-pont-01' : 'text-pont-grey'}`}
              >
                {date ? formatPickerDate(date) : '날짜 선택'}
              </button>
            </FormRow>
            {openPicker === 'date' && (
              <MiniCalendar
                value={date}
                onSelect={(d) => {
                  setDate(d)
                  setOpenPicker(null)
                }}
                className="border-b border-stroke-01 pb-3"
              />
            )}

            {/* 카테고리·공개 상태가 빠지면서 마지막 행 */}
            <FormRow
              icon={Clock}
              label="시간"
              last={!(timeEnabled && openPicker === 'time')}
            >
              <div className="flex items-center gap-3">
                {timeEnabled && (
                  <button
                    type="button"
                    onClick={() => togglePicker('time')}
                    className="text-sm tabular-nums text-pont-02 hover:opacity-70"
                  >
                    {formatTimeLabel(time || nowTimeStr())}
                  </button>
                )}
                <ToggleSwitch
                  checked={timeEnabled}
                  aria-label="시간 설정"
                  onChange={() => {
                    // 켜면 시간 휠을 바로 펼친다 (Figma). 시간이 비어 있으면 지금 시각으로 채운다
                    if (!timeEnabled && !time) setTime(nowTimeStr())
                    setOpenPicker(timeEnabled ? null : 'time')
                    setTimeEnabled((t) => !t)
                  }}
                />
              </div>
            </FormRow>
            {timeEnabled && openPicker === 'time' && (
              <TimeWheelPicker
                value={time || nowTimeStr()}
                onChange={setTime}
                className="py-3"
              />
            )}

            {/* 카테고리·공개 상태는 API에서 제거됨
						<FormRow icon={<LayoutList size={16} />} label="카테고리">
							<DropdownSelect
								options={CATEGORY_OPTIONS}
								value={category}
								onChange={setCategory}
							/>
						</FormRow>

						<FormRow icon={<Lock size={16} />} label="공개 상태" last>
							<DropdownSelect
								options={PUBLIC_OPTIONS}
								value={isPublic}
								onChange={setIsPublic}
							/>
						</FormRow>
						*/}
          </>
        )}
      </FormCard>

      {/* 공휴일 제외: Figma 시안에는 없지만 서버 값이라 유지 */}
      {isRoutine && (
        <div className="flex items-center gap-2 px-1">
          <Checkbox
            checked={excludeHolidays}
            onChange={() => setExcludeHolidays((v) => !v)}
            aria-label="공휴일 제외"
          />
          <span className="text-sm text-pont-02">공휴일 제외</span>
        </div>
      )}

      {/* 웹은 알림 설정을 넣지 않는다 (Figma 일정 추가의 '알림' 행 제외) */}

      {/* 메모는 API에서 제거됨
			<textarea
				value={memo}
				onChange={(e) => setMemo(e.target.value)}
				placeholder="메모"
				rows={4}
				className="flex-1 resize-none rounded-xl bg-gray-50 p-4 text-sm text-gray-700 outline-none placeholder:text-gray-300 focus:ring-1 focus:ring-[#B286FD]"
			/>
			*/}

      <button
        type="button"
        onClick={handleSave}
        disabled={!title.trim()}
        className="mt-auto w-full rounded-md bg-key-01 py-3.5 text-sm font-semibold text-white transition-colors hover:bg-key-01-b disabled:bg-back-02 disabled:text-pont-grey"
      >
        {mode === 'create' ? '등록하기' : '수정하기'}
      </button>
    </div>
  )
}
