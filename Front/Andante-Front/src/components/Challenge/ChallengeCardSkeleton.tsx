import { Skeleton } from "@/components/ui/skeleton";

export default function ChallengeCardSkeleton() {
	return (
		<div className="shadow-custom rounded-2xl dark:bg-gray-700">
			<div className="relative">
				<Skeleton className="w-full h-[134px] object-cover rounded-tl-2xl rounded-tr-2xl" />
				<Skeleton className="absolute left-[8px] top-[8px] h-5 w-12 rounded-2xl" />
				<Skeleton className="absolute right-[8px] top-[8px] h-5 w-5 rounded-full" />
			</div>
			<div className="flex">
				<div className="flex flex-col p-1.5 flex-1">
					<Skeleton className="h-4 w-full mb-1" />
					<Skeleton className="h-3 w-1/2 mb-2" />
					<div className="flex gap-1">
						<Skeleton className="h-5 w-12 rounded-2xl" />
						<Skeleton className="h-5 w-12 rounded-2xl" />
					</div>
				</div>
				<div className="flex items-center justify-center p-1.5">
					<Skeleton className="h-4 w-8" />
				</div>
			</div>
		</div>
	);
}
