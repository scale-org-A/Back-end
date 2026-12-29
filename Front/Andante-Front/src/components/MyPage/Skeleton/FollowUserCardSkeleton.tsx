import { Skeleton } from "@/components/ui/skeleton";

export default function FollowUserCardSkeleton() {
	return (
		<div className="flex py-2 h-20">
			{/* 프로필 이미지 스켈레톤 */}
			<div className="flex items-center justify-center">
				<Skeleton className="w-16 h-16 rounded-full" />
			</div>
			{/* 닉네임 및 버튼 스켈레톤 */}
			<div className="flex flex-grow justify-between items-center ml-3">
				<Skeleton className="w-24 h-4" />
				<Skeleton className="w-20 h-8 rounded-2xl" />
			</div>
		</div>
	);
}
