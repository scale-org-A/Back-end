import { useRef, useState, useEffect } from "react";
import {
	LineChart,
	Line,
	XAxis,
	YAxis,
	CartesianGrid,
	Tooltip,
} from "recharts";
import { VscGraphLine } from "react-icons/vsc";
import { useQuery } from "@tanstack/react-query";
import { getRecentChallengeRecordsAPI } from "@/api/challenge";
import useAuthStore from "@/lib/store/authStore";
import { ChallengeRecordsProps } from "@/types/Challenge.ts";

export default function ChallengeRecords({
	challengeId,
}: ChallengeRecordsProps) {
	const { token } = useAuthStore();
	const containerRef = useRef<HTMLDivElement>(null);
	const [chartWidth, setChartWidth] = useState(560);
	const [containerMaxWidth, setContainerMaxWidth] = useState(560);

	useEffect(() => {
		const updateWidth = () => {
			const newMaxWidth =
				window.innerWidth < 600 ? window.innerWidth - 20 : 560;
			setContainerMaxWidth(newMaxWidth);

			if (containerRef.current) {
				setChartWidth(containerRef.current.offsetWidth);
			}
		};

		updateWidth();

		window.addEventListener("resize", updateWidth);
		return () => window.removeEventListener("resize", updateWidth);
	}, []);

	const { data: records, isLoading } = useQuery({
		queryKey: ["recentRecords", challengeId],
		queryFn: () => getRecentChallengeRecordsAPI(challengeId),
		enabled: !!challengeId && !!token,
		select: (data) =>
			[...data]
				.sort(
					(a, b) =>
						new Date(a.createdAt).getTime() - new Date(b.createdAt).getTime(),
				)
				.map((record) => ({
					...record,
					createdAt: new Date(record.createdAt)
						.toLocaleDateString("ko-KR", {
							month: "2-digit",
							day: "2-digit",
						})
						.replace(". ", "-")
						.replace(".", ""),
				})),
	});

	// Not logged in view
	if (!token) {
		return (
			<div
				ref={containerRef}
				style={{ maxWidth: `${containerMaxWidth}px` }}
				className="flex flex-col border rounded-2xl w-full gap-6 py-5"
			>
				<div className="flex items-center gap-2 px-5">
					<VscGraphLine className="text-gray-600" />
					<span className="font-bold">최근 나의 도전 기록</span>
				</div>
				<div className="flex justify-center items-center h-[300px] text-gray-500">
					로그인 후 도전 기록을 확인해보세요!
				</div>
			</div>
		);
	}

	// Loading view
	if (isLoading) {
		return (
			<div
				ref={containerRef}
				style={{ maxWidth: `${containerMaxWidth}px` }}
				className="flex flex-col border rounded-2xl w-full gap-6 py-5"
			>
				<div className="flex items-center gap-2 px-5">
					<VscGraphLine className="text-gray-600" />
					<span className="font-bold">최근 나의 도전 기록</span>
				</div>
				<div className="animate-pulse h-[300px] bg-gray-100 rounded-lg mx-5" />
			</div>
		);
	}

	// No records view
	if (!records || records.length === 0) {
		return (
			<div
				ref={containerRef}
				style={{ maxWidth: `${containerMaxWidth}px` }}
				className="flex flex-col border rounded-2xl w-full gap-6 py-5"
			>
				<div className="flex items-center gap-2 px-5">
					<VscGraphLine className="text-gray-600" />
					<span className="font-bold">최근 나의 도전 기록</span>
				</div>
				<div className="flex justify-center items-center h-[300px] text-gray-500">
					아직 도전 기록이 없어요!
				</div>
			</div>
		);
	}

	return (
		<div
			ref={containerRef}
			style={{ maxWidth: `${containerMaxWidth}px` }}
			className="flex flex-col border rounded-2xl w-full gap-6 py-5"
		>
			<div className="flex items-center gap-2 px-5">
				<VscGraphLine className="text-gray-600" />
				<span className="font-bold">최근 나의 도전 기록</span>
			</div>

			<LineChart
				width={chartWidth}
				height={300}
				data={records}
				margin={{ left: -10, right: 40, bottom: 30 }}
			>
				<CartesianGrid strokeDasharray="3 3" stroke="#eee" />
				<XAxis
					dataKey="createdAt"
					tick={{ fontSize: 12 }}
					stroke="#888"
					axisLine={false}
					tickLine={false}
					dy={10}
					label={{
						value: "도전 날짜",
						position: "bottom",
						offset: 15,
						style: { fill: "#666" },
					}}
				/>
				<YAxis
					domain={[0, 100]}
					tick={{ fontSize: 12 }}
					stroke="#888"
					axisLine={false}
					tickLine={false}
				/>
				<Tooltip
					contentStyle={{
						backgroundColor: "var(--tooltip-bg, #fff)",
						border: "1px solid #ddd",
						borderRadius: "4px",
						color: "var(--tooltip-text, #000)"
					}}
					formatter={(value) => [`${value}`, "유사도"]}
					labelFormatter={(label) => `${label}`}
					wrapperClassName="dark:!bg-gray-800 dark:[--tooltip-bg:rgb(31,41,55)] dark:[--tooltip-text:rgb(229,231,235)]"
				/>
				<Line
					type="monotone"
					dataKey="similarity"
					stroke="#14B8CF"
					strokeWidth={2}
					dot={{
						fill: "#fff",
						stroke: "#14B8CF",
						strokeWidth: 2,
						r: 4,
					}}
					activeDot={{
						fill: "#14B8CF",
						r: 6,
					}}
				/>
			</LineChart>
		</div>
	);
}
