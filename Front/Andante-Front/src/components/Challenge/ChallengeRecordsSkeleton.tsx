import { Skeleton } from "@/components/ui/skeleton";

export default function ChallengeRecordsSkeleton() {
	return (
		<div className="flex flex-col border rounded-2xl w-full p-5">
			<Skeleton className="w-full h-6 mb-6" />
			{/* 차트 영역 */}
			<Skeleton className="w-full h-48 rounded" />
		</div>
	);
}
