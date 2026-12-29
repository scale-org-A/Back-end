import { Skeleton } from "@/components/ui/skeleton";

export default function ChallengeListHeaderSkeleton() {
	return (
		<div className="flex justify-between items-center">
			<div className="flex gap-2 items-center">
				<Skeleton className="h-8 w-32 rounded-2xl" />
				<Skeleton className="h-6 w-48 rounded-2xl" />
			</div>
			<Skeleton className="h-6 w-6 rounded-full" />
		</div>
	);
}
