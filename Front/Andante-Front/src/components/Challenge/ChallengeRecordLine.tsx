import { Line } from "react-chartjs-2";
import {
	Chart as ChartJS,
	CategoryScale,
	LinearScale,
	PointElement,
	LineElement,
	Title,
	Tooltip,
	Legend,
	ChartData,
	ChartOptions,
} from "chart.js";
import annotationPlugin from "chartjs-plugin-annotation";
import { useTheme } from "../theme-provider";
import { ChallengeLineProps } from "@/types/Challenge";
import { useMemo } from "react";

ChartJS.register(
	CategoryScale,
	LinearScale,
	PointElement,
	LineElement,
	Title,
	Tooltip,
	Legend,
	annotationPlugin,
);

export default function ChallengeRecordChart({ records }: ChallengeLineProps) {
	const { theme } = useTheme();
	const isDarkMode = theme === "dark"; // 다크모드 여부 확인

	const averageSimilarity = useMemo(
		() =>
			records.reduce((sum, item) => sum + item.similarity, 0) / records.length,
		[records],
	);
	const maxIndex = useMemo(
		() =>
			records.findIndex(
				(item) =>
					item.similarity === Math.max(...records.map((r) => r.similarity)),
			),
		[records],
	);

	const minIndex = useMemo(
		() =>
			records.findIndex(
				(item) =>
					item.similarity === Math.min(...records.map((r) => r.similarity)),
			),
		[records],
	);

	const data: ChartData<"line", number[], string> = {
		labels: records.map((_, index) => String(index)),

		datasets: [
			{
				label: "챌린지 기록",
				data: records.map((item) => Number(item.similarity)),
				borderColor: (context) => {
					const dataArray = data.datasets[0].data;
					const value = context.raw;

					// 데이터가 하나이거나 모든 값이 동일한 경우, 색상 지정하지 않음
					if (
						dataArray.length <= 1 ||
						dataArray.every((val) => val === dataArray[0])
					) {
						return !isDarkMode ? "rgba(0, 0, 0, 1)" : "rgba(220,220,220,1)";
					}

					// 최고값에 색상 지정
					if (value === Math.max(...dataArray)) {
						return "red";
					}

					// 최저값에 색상 지정
					if (value === Math.min(...dataArray)) {
						return "blue";
					}

					// 나머지 값은 기본 색상
					return !isDarkMode ? "rgba(0, 0, 0, 1)" : "rgba(220,220,220,1)";
				},
				backgroundColor: "rgba(75,192,192,0.2)",
				fill: true,
				pointBackgroundColor: (context) => {
					const dataArray = data.datasets[0].data;
					const value = context.raw;

					// 데이터가 하나이거나 모든 값이 동일한 경우, 색상 지정하지 않음
					if (
						dataArray.length <= 1 ||
						dataArray.every((val) => val === dataArray[0])
					) {
						return !isDarkMode ? "rgba(0, 0, 0, 1)" : "rgba(220,220,220,1)";
					}

					// 최고값에 색상 지정
					if (value === Math.max(...dataArray)) {
						return "red";
					}

					// 최저값에 색상 지정
					if (value === Math.min(...dataArray)) {
						return "blue";
					}

					// 나머지 값은 기본 색상
					return !isDarkMode ? "rgba(0, 0, 0, 1)" : "rgba(220,220,220,1)";
				},
				pointHoverBackgroundColor: "rgba(0, 0, 0, 0.8)", // hover 시 포인트 색상
				pointRadius: 6, // 포인트 크기
				pointHoverRadius: 8, // hover 시 포인트 크기 증가
			},
		],
	};

	// 옵션 타입 지정
	const options: ChartOptions<"line"> = {
		responsive: true,
		plugins: {
			title: {
				display: true,
				text: `시간에 따른 나의 유사도 변화`,
				font: {
					size: 15,
				},
			},
			legend: {
				display: false, // 범례(label) 숨기기
			},
			tooltip: {
				// 툴팁 스타일 수정
				backgroundColor: "rgba(0, 0, 0, 0.7)", // 툴팁 배경색
				titleFont: {
					size: 12, // 툴팁 제목 글꼴 크기
				},
				bodyFont: {
					size: 12, // 툴팁 본문 글꼴 크기
				},
				padding: 8, // 툴팁 내의 여백
				cornerRadius: 6, // 툴팁 모서리 둥글게
				caretSize: 8, // 툴팁의 화살표 크기
				callbacks: {
					title: (context) => {
						const index = context[0].dataIndex;
						const formattedDate = new Intl.DateTimeFormat("ko-KR", {
							year: "numeric",
							month: "short",
							day: "numeric",
						}).format(new Date(records[index].createdAt));

						return [`${index + 1}회차`, formattedDate];
					},
					label: (context) => `${(context.raw as number).toFixed(2)}%`,
				},
			},
			annotation: {
				annotations: (() => {
					const dataArray = data.datasets[0].data;

					// 데이터가 하나이거나 모든 값이 동일한 경우
					if (
						dataArray.length <= 1 ||
						dataArray.every((val) => val === dataArray[0])
					) {
						return [
							{
								type: "label",
								xValue: data.labels ? Number(data.labels[0]) : undefined,
								yValue: Math.max(...dataArray),
								content: `${Math.max(...dataArray)}%`,
								backgroundColor: "gray",
								borderColor: "gray",
								borderRadius: 16,
								color: "white",
								font: {
									size: 12,
								},
								yAdjust: -25,
							},
							{
								type: "line",
								yMin: averageSimilarity,
								yMax: averageSimilarity,
								borderColor: "gray",
								borderWidth: 2,
								borderDash: [6, 6], // 점선 스타일
							},
						];
					}
					return [
						{
							type: "label",
							xValue: data.labels ? Number(data.labels[maxIndex]) : undefined,
							yValue: Math.max(...dataArray),
							content: `${Math.max(...dataArray)}%`,
							backgroundColor: "red",
							borderColor: "red",
							borderRadius: 16,
							color: "white",
							font: {
								size: 12,
							},
							yAdjust: -25,
						},
						{
							type: "label",
							xValue: data.labels ? Number(data.labels[minIndex]) : undefined,
							yValue: Math.min(...dataArray),
							content: `${Math.min(...dataArray)}%`,
							backgroundColor: "blue",
							borderColor: "blue",
							color: "white",
							borderRadius: 16,
							font: {
								size: 12,
							},
							yAdjust: 25,
						},
						{
							type: "line",
							yMin: averageSimilarity,
							yMax: averageSimilarity,
							borderColor: "gray",
							borderWidth: 2,
							borderDash: [6, 6], // 점선 스타일
						},
					];
				})(),
			},
		},
		scales: {
			x: {
				display: false, // x축 레이블 숨기기
				offset: true,
			},
			y: {
				min: 0,
				max: 120,
				beginAtZero: true,
				offset: true,
				ticks: {
					stepSize: 20,
					callback: (tickValue: string | number) => {
						if (typeof tickValue === "number" && tickValue > 100) {
							return "";
						}
						return tickValue;
					},
				},
				grid: {
					color: (context: { tick: { value: number } }) => {
						if (context.tick.value > 100) {
							return "rgba(0,0,0,0)";
						}
						if (isDarkMode) {
							return "rgba(100, 100, 100, 0.5)";
						}
						return "rgba(0, 0, 0, 0.1)";
					},
				},
			},
		},
	};

	return <Line data={data} options={options} className="px-5 my-6" />;
}
