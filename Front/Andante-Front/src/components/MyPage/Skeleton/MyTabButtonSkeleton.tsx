import { Skeleton } from "../../ui/skeleton";

export default function MyTabButtonSkeleton() {
	return (
		<section className="gap-2 flex flex-row justify-center py-6">
			<Skeleton className="w-[100px] h-[30px]" />
			<Skeleton className="w-[100px] h-[30px]" />
			<Skeleton className="w-[100px] h-[30px]" />
			<Skeleton className="w-[100px] h-[30px]" />
		</section>
	);
}
