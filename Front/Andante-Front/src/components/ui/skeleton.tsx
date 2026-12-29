import { cn } from "@/lib/utils";

const temp = "temp";

function Skeleton({
	className,
	...props
}: React.HTMLAttributes<HTMLDivElement>) {
	return (
		<div
			className={cn("animate-pulse rounded-md bg-primary/10", className)}
			/* eslint-disable react/jsx-props-no-spreading */
			{...props}
		/>
	);
}

export { Skeleton, temp };
