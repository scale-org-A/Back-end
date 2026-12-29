import { Skeleton } from "../../ui/skeleton";

export default function MyJindoSklelton() {
	return (
		<section className="px-16">
			<section className="pb-1 flex flex-row justify-between pt-6">
				<Skeleton className="w-24 h-4 rounded-md dark:bg-gray-500" />
				<Skeleton className="w-6 h-6 rounded-full dark:bg-gray-500" />
			</section>

			<Skeleton className="grid grid-cols-10 gap-4 py-3 h-40" />
		</section>
	);
}
