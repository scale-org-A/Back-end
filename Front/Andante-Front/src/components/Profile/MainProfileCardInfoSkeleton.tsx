import { Skeleton } from "@/components/ui/skeleton";

export default function MainProfileCardInfoSkeleton() {
	return (
		<div className="flex">
			<div className="p-2.5">
				<Skeleton className="w-32 h-32 rounded-full " />
			</div>
			<div className="flex flex-col p-2.5 flex-grow justify-between">
				<div className="flex justify-between items-center">
					<Skeleton className="w-24 h-6 rounded-md" />
					<Skeleton className="w-16 h-8 rounded-2xl" />
				</div>
				<div className="flex flex-col gap-1">
					<Skeleton className="w-16 h-4 rounded-md" />
					<Skeleton className="w-full h-4 rounded-md" />
				</div>
			</div>
		</div>
	);
}
