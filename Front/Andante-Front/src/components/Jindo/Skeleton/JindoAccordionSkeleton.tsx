import { Skeleton } from "@/components/ui/skeleton";

export default function JindoAccordionSkeleton() {
	return (
		<section className="px-4 py-4">
			<div className="space-y-3">
				<Skeleton className="w-full h-10 bg-gray-300  rounded" />
			</div>
		</section>
	);
}
