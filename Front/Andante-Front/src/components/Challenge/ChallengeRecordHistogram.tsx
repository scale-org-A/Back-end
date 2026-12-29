import { Bar } from "react-chartjs-2";
import {
	Chart as ChartJS,
	CategoryScale,
	LinearScale,
	BarElement,
	Title,
	Tooltip,
	Legend,
	ChartData,
	ChartOptions,
} from "chart.js";
import { useTheme } from "../theme-provider";
import { ChallengeRecordHistogramProps } from "@/types/Challenge";
import useUserStore from "@/lib/store/userStore";
import { useMemo } from "react";

ChartJS.register(
	CategoryScale,
	LinearScale,
	BarElement,
	Title,
	Tooltip,
	Legend,
);

export default function ChallengeRecordHistogram({
	records,
}: ChallengeRecordHistogramProps[]) {
	const { theme } = useTheme();
	const isDarkMode = theme === "dark"; // 다크모드 여부 확인
	const user = useUserStore((state) => state.user);
	const userId = user?.id;

	const similarities = records.map((record) => record.similarity);

	const myRecord = useMemo(() => {
		const myScore = records.find(
			(record) => record.userId === userId,
		)?.similarity;
		return myScore && (myScore <= 60 ? 0 : Math.floor((myScore - 60) / 5) + 1);
	}, [records, userId]);

	// 히스토그램 데이터 처리
	const bins = useMemo(() => {
		const newBins = Array(9).fill(0); // 60 이하, 60-64, 65-69, ..., 95-99 구간

		similarities.forEach((similarity) => {
			if (similarity <= 60) {
				newBins[0]++; // 60 이하
			} else {
				const binIndex = Math.floor((similarity - 60) / 5) + 1; // 60 이상부터 5점 단위로 구간 계산
				newBins[binIndex]++;
			}
		});
		return newBins;
	}, [similarities]);

	// 차트 데이터
	const data: ChartData<"bar", number[], string> = {
		labels: [
			"60 이하", // 60점 이하를 하나로 묶음
			...Array.from(
				{ length: 8 },
				(_, index) => `${60 + index * 5}-${65 + index * 5}`,
			),
		], // 60점 이상은 5점 단위로 구간 생성
		datasets: [
			{
				label: "유사도 달성 유저 수",
				data: bins,
				backgroundColor: bins.map(
					(_, index) =>
						index === myRecord
							? "rgba(255, 99, 132, 0.7)" // 내 점수에 해당하는 구간은 빨간색
							: isDarkMode
							? "rgba(75, 192, 192, 0.7)" // 다크모드일 때 기본 색상
							: "rgba(75, 192, 192, 0.5)", // 라이트모드일 때 기본 색상
				),
				borderColor: "white",
				borderWidth: 1,
				barPercentage: 1,
				categoryPercentage: 1,
			},
		],
	};

	// 차트 옵션
	const options: ChartOptions<"bar"> = {
		responsive: true,
		plugins: {
			title: {
				display: true,
				text: `참여 유저들의 최고기록 분포`,
				font: {
					size: 15,
				},
				padding: {
					top: 5,
					bottom: 50, // 상단 여백을 20px로 설정
				},
			},
			tooltip: {
				backgroundColor: "rgba(0, 0, 0, 0.7)", // 툴팁 배경색
				titleFont: { size: 12 },
				bodyFont: { size: 12 },
				padding: 8,
				cornerRadius: 6,
				caretSize: 8,
			},

			legend: {
				display: false, // 범례 숨기기
			},
		},
		scales: {
			x: {
				display: true,
				offset: true,
				grid: {
					display: false, // x축 격자선 제거
				},
			},
			y: {
				beginAtZero: true,
				grid: {
					display: false, // x축 격자선 제거
				},
			},
		},
	};

	return <Bar data={data} options={options} className="px-5 my-6" />;
}
