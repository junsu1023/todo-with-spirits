import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { X } from 'lucide-react'
import { useState } from 'react'
import { getSpiritList, type Spirit } from '@/entity/spirit'
import { SpiritCard } from '@/entity/spirit/ui/SpiritCard'
import { cn } from '@/lib/utils'
import {
  Dialog,
  DialogClose,
  DialogPopup,
  DialogTitle,
  DialogTrigger,
} from '@/shared/ui/dialog'
import { DropdownSelect } from '@/shared/ui/dropdown-select'
import { changeRepresentativeSpirit } from '../api/mutate'

// 정령 도감 (이전: '대표 정령 변경' 보유 정령 모달)
// 화면 구성·정렬·컬렉션은 android 도감(feature/bestiary)과 같다. 대표 정령 변경은 보유 정령을 골라 아래 버튼으로 한다

type CollectionTab = '전체' | '컬렉션 별'
const TABS: CollectionTab[] = ['전체', '컬렉션 별']

// android BestiarySortOption과 같은 정렬
const SORT_OPTIONS = ['호감도 순', '획득 순', '미보유 순'] as const
type SortOption = (typeof SORT_OPTIONS)[number]

function sortSpirits(spirits: Spirit[], sort: SortOption) {
  switch (sort) {
    // 미보유는 호감도가 0이라 뒤로 간다. 같은 호감도는 도감 순서를 유지한다
    case '호감도 순':
      return [...spirits].sort(
        (a, b) => (b.affectionLevel ?? 0) - (a.affectionLevel ?? 0),
      )
    // 획득 일자가 응답에 없어, 만난 순서대로 커지는 spiritId로 정렬한다. 미보유는 도감 순서로 뒤에 둔다
    case '획득 순':
      return [...spirits].sort(
        (a, b) =>
          Number(b.isOwned) - Number(a.isOwned) ||
          (b.spiritId ?? 0) - (a.spiritId ?? 0),
      )
    // 미보유를 앞에 두고, 각 묶음 안에서는 도감 순서를 유지한다
    case '미보유 순':
      return [...spirits].sort((a, b) => Number(a.isOwned) - Number(b.isOwned))
  }
}

// todo: 서버 도감 응답에 컬렉션 필드가 생기면 그 값으로 묶고 이 임시 분류는 지운다
// 지금은 android와 같이 도감 순서 앞의 5종을 자연, 나머지를 스페셜로 나눈다
const DUMMY_NATURE_COUNT = 5
const COLLECTIONS = [
  {
    label: '자연',
    headerClass: 'bg-key-01-op text-key-01-b',
    pick: (spirits: Spirit[]) => spirits.slice(0, DUMMY_NATURE_COUNT),
  },
  {
    label: '스페셜',
    headerClass: 'bg-key-02-op text-key-02-b',
    pick: (spirits: Spirit[]) => spirits.slice(DUMMY_NATURE_COUNT),
  },
]

const countText = (spirits: Spirit[]) =>
  `${spirits.filter((s) => s.isOwned).length}/${spirits.length}`

export function SpiritListModal({
  representativeId,
}: {
  representativeId: number
}) {
  const [selectedId, setSelectedId] = useState<number>(representativeId)
  const [open, setOpen] = useState(false)
  const [tab, setTab] = useState<CollectionTab>('전체')
  const [sort, setSort] = useState<SortOption>('호감도 순')
  const queryClient = useQueryClient()

  const handleOpenChange = (next: boolean) => {
    if (next) setSelectedId(representativeId)
    setOpen(next)
  }

  const {
    data: spiritListData,
    isPending,
    isError,
  } = useQuery({
    queryKey: ['spirit', 'list'],
    queryFn: getSpiritList,
    enabled: open,
  })

  // GET api/spirits는 정령도감 (보유하지 않은 종류 포함, 서버 도감 순서)
  const spirits =
    spiritListData?.result === 'success' ? spiritListData.detail : []

  const { mutate: changeRepresentative, isPending: isChanging } = useMutation({
    mutationFn: changeRepresentativeSpirit,
    onSuccess: (res) => {
      if (res.result !== 'success') return
      queryClient.invalidateQueries({ queryKey: ['spirit', 'current'] })
      queryClient.invalidateQueries({ queryKey: ['spirit', 'list'] })
      setOpen(false)
    },
  })

  // 대표 정령 변경(PATCH api/spirits/current)의 id는 정령 개체 id(spiritId)
  const renderCard = (spirit: Spirit) => (
    <SpiritCard
      key={spirit.speciesId}
      spirit={spirit}
      isSelected={spirit.spiritId !== null && selectedId === spirit.spiritId}
      onClick={
        spirit.spiritId !== null
          ? () => setSelectedId(spirit.spiritId as number)
          : undefined
      }
    />
  )

  return (
    <Dialog open={open} onOpenChange={handleOpenChange}>
      <DialogTrigger className="flex-1 rounded-md bg-key-01 py-2 text-sm font-medium text-white transition-colors hover:bg-key-01-b">
        정령 도감
      </DialogTrigger>

      <DialogPopup className="flex max-h-[90vh] max-w-2xl flex-col overflow-hidden rounded-lg bg-back-01 ring-stroke-01">
        <div className="mb-4 flex items-center justify-between">
          <DialogTitle className="text-pont-01">정령 도감</DialogTitle>
          <DialogClose
            className="flex h-7 w-7 items-center justify-center rounded-full text-pont-02 transition-colors hover:bg-back-02"
            aria-label="닫기"
          >
            <X size={16} />
          </DialogClose>
        </div>

        {/* 탭 (Figma: 밑줄 탭) */}
        <div className="mb-4 grid grid-cols-2 border-b border-stroke-01">
          {TABS.map((t) => (
            <button
              key={t}
              type="button"
              onClick={() => setTab(t)}
              className={cn(
                '-mb-px border-b-2 pb-2.5 text-sm transition-colors',
                tab === t
                  ? 'border-pont-01 font-medium text-pont-01'
                  : 'border-transparent text-pont-grey hover:text-pont-02',
              )}
            >
              {t}
            </button>
          ))}
        </div>

        <div className="flex-1 overflow-y-auto">
          {isPending && (
            <p className="py-10 text-center text-sm text-pont-02">
              불러오는 중...
            </p>
          )}
          {isError && (
            <p className="py-10 text-center text-sm text-sub-02">
              불러오기 실패
            </p>
          )}
          {spiritListData?.result === 'success' &&
            (spirits.length === 0 ? (
              <p className="py-10 text-center text-sm text-pont-02">
                도감에 정령이 없습니다.
              </p>
            ) : tab === '전체' ? (
              <div className="flex flex-col gap-3">
                <div className="flex items-center justify-between">
                  <span className="text-xl text-pont-01">
                    {countText(spirits)}
                  </span>
                  <DropdownSelect
                    options={[...SORT_OPTIONS]}
                    value={sort}
                    onChange={(v) => setSort(v as SortOption)}
                  />
                </div>
                <div className="grid grid-cols-4 gap-3 sm:grid-cols-5">
                  {sortSpirits(spirits, sort).map(renderCard)}
                </div>
              </div>
            ) : (
              <div className="flex flex-col gap-4">
                {COLLECTIONS.map((collection) => {
                  const items = collection.pick(spirits)
                  if (items.length === 0) return null
                  return (
                    <section
                      key={collection.label}
                      className="overflow-hidden rounded-md border border-stroke-01 bg-white"
                    >
                      <div
                        className={cn(
                          'flex items-center justify-between px-3 py-1.5 text-sm',
                          collection.headerClass,
                        )}
                      >
                        <span>{collection.label}</span>
                        <span className="text-xs">({countText(items)})</span>
                      </div>
                      <div className="grid grid-cols-4 gap-3 p-3 sm:grid-cols-5">
                        {items.map(renderCard)}
                      </div>
                    </section>
                  )
                })}
              </div>
            ))}
        </div>

        {/* 대표 정령 변경: 보유한 정령을 고른 뒤 설정 */}
        <div className="mt-4 flex gap-2 border-t border-stroke-01 pt-4">
          <DialogClose className="flex-1 rounded-md border border-stroke-01 bg-white py-2.5 text-sm font-medium text-pont-01 transition-colors hover:bg-back-02">
            닫기
          </DialogClose>
          <button
            type="button"
            onClick={() => changeRepresentative(selectedId)}
            disabled={selectedId === representativeId || isChanging}
            className="flex-1 rounded-md bg-key-01 py-2.5 text-sm font-medium text-white transition-colors hover:bg-key-01-b disabled:cursor-not-allowed disabled:bg-back-02 disabled:text-pont-grey"
          >
            {isChanging ? '변경 중...' : '대표 정령으로 설정'}
          </button>
        </div>
      </DialogPopup>
    </Dialog>
  )
}
