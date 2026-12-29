import { Skeleton } from "@/components/ui/skeleton";

export default function ChallengeParticipationSkeleton() {
	return (
		<div className="flex flex-col gap-3 justify-center">
			<Skeleton className="w-full h-6" />
			<div className="flex gap-5 justify-center">
				<Skeleton className="w-[130px] h-[40px]" />
				<Skeleton className="w-[130px] h-[40px]" />
			</div>
		</div>
	);
}
