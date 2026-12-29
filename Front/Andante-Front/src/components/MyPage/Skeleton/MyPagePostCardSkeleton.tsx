import { Skeleton } from "@/components/ui/skeleton";

export default function MyPagePostCardSkeleton() {
	return (
		<section className="mx-[10px] grid grid-cols-3 justify-items-center gap-4">
			<div className="group relative">
				<Skeleton className="rounded-2xl w-[180px] h-[180px]" />
				<section className="absolute inset-0 flex rounded-2xl items-center justify-center px-4 bg-black/50 text-white opacity-0 transition-opacity group-hover:opacity-100 w-[180px] h-[180px]">
					<div className="flex items-center gap-2 mr-2">
						<Skeleton className="w-4 h-4" />
						<Skeleton className="w-16 h-4" />
					</div>
					<div className="flex items-center gap-2">
						<Skeleton className="w-4 h-4" />
						<Skeleton className="w-16 h-4" />
					</div>
				</section>
			</div>
			<div className="group relative">
				<Skeleton className="rounded-2xl w-[180px] h-[180px]" />
				<section className="absolute inset-0 flex rounded-2xl items-center justify-center px-4 bg-black/50 text-white opacity-0 transition-opacity group-hover:opacity-100 w-[180px] h-[180px]">
					<div className="flex items-center gap-2 mr-2">
						<Skeleton className="w-4 h-4" />
						<Skeleton className="w-16 h-4" />
					</div>
					<div className="flex items-center gap-2">
						<Skeleton className="w-4 h-4" />
						<Skeleton className="w-16 h-4" />
					</div>
				</section>
			</div>
			<div className="group relative">
				<Skeleton className="rounded-2xl w-[180px] h-[180px]" />
				<section className="absolute inset-0 flex rounded-2xl items-center justify-center px-4 bg-black/50 text-white opacity-0 transition-opacity group-hover:opacity-100 w-[180px] h-[180px]">
					<div className="flex items-center gap-2 mr-2">
						<Skeleton className="w-4 h-4" />
						<Skeleton className="w-16 h-4" />
					</div>
					<div className="flex items-center gap-2">
						<Skeleton className="w-4 h-4" />
						<Skeleton className="w-16 h-4" />
					</div>
				</section>
			</div>
		</section>
	);
}
