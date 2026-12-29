import { Skeleton } from "@/components/ui/skeleton";

export default function ChallengeSheetSkeleton() {
	return (
		<div className="flex flex-col gap-4 p-5 border rounded-2xl">
			{/* 악보 미리보기 이미지 */}
			<Skeleton className="w-full h-[400px] rounded" />
			{/* 썸네일 Carousel 영역 */}
			<Skeleton className="w-full h-[150px] rounded" />
			{/* 다운로드 버튼 영역 */}
			<Skeleton className="w-full h-10 rounded" />
		</div>
	);
}
