import { MyJindoWithIndexProps } from "@/types/MyPage";
import {
	Tooltip,
	TooltipContent,
	TooltipProvider,
	TooltipTrigger,
} from "../ui/tooltip";

const LEVEL_COLORS = [
	"#E2E2E2", // Level 0 (default)
	"#1BD8F2", // Level 1
	"#18C9E2", // Level 2
	"#14B8CF", // Level 3
	"#0288A6", // Level 4
	"#01576F", // Level 5
];

export default function MyJindo({
	createdAt,
	count,
	level,
}: MyJindoWithIndexProps) {
	const textColor = level === 0 ? "#888888" : "#FFFFFF";
	return (
		<TooltipProvider key={createdAt} delayDuration={100}>
			<Tooltip>
				<TooltipTrigger asChild>
					<div
						className="w-8 h-8 rounded-full flex items-center justify-center text-xs font-semibold cursor-pointer"
						style={{
							backgroundColor: LEVEL_COLORS[level],
							color: textColor,
						}}
					>
						{parseInt(createdAt.split("-")[2], 10)}
					</div>
				</TooltipTrigger>
				<TooltipContent className="p-2 rounded-md text-sm">
					<p>{count}</p>
				</TooltipContent>
			</Tooltip>
		</TooltipProvider>
	);
}
