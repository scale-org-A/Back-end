import { Skeleton } from "@/components/ui/skeleton";

export default function ChallengeSongSkeleton() {
	return (
		<div className="flex flex-col gap-4 p-5 border rounded-2xl dark:bg-gray-700">
			<div className="flex flex-col sm:flex-row sm:items-center justify-between">
				<Skeleton className="w-1/3 h-6" />
				<Skeleton className="w-1/2 h-4" />
			</div>
			{/* 오디오 컨트롤 영역 */}
			<Skeleton className="w-full h-10" />
			{/* 추가 콘텐츠 영역 (예: 설명) */}
			<Skeleton className="w-full h-6" />
		</div>
	);
}
