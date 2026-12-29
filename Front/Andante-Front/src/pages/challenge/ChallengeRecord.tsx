import { useQuery } from "@tanstack/react-query";
import { useParams } from "react-router";
import { useState } from "react";
import {
	ChallengeRecordTable,
	ChallengeRecordTitle,
} from "@/components/Challenge";
import ChallengeRecordChart from "@/components/Challenge/ChallengeRecordLine";
import {
	ChallengeRecordHistogramProps,
	ChallengeRecordProps,
} from "@/types/Challenge";
import {
	getChallengeMaxUserSimilarity,
	getChallengeRecordStatAPI,
	getChallengesRecordAPI,
} from "@/api/challenge";
import ChallengeStatisticsTable from "@/components/Challenge/ChallengeStatisticsTable";
import ChallengeRecordSkeleton from "@/components/Challenge/ChallengeRecordSkeleton";
import NotFound404 from "../commons/NotFound404";
import { JindoStatisticProps } from "@/types/Jindo";
import useUserStore from "@/lib/store/userStore";
import ChallengeRecordHistogram from "@/components/Challenge/ChallengeRecordHistogram";

export default function ChallengeRecord() {
	const { challengeId } = useParams<{ challengeId: string }>();
	const user = useUserStore((state) => state.user);
	const userId = user?.id;

	const { data, isLoading, isError } = useQuery<ChallengeRecordProps>({
		queryKey: ["score", challengeId, userId],
		queryFn: () => getChallengesRecordAPI(challengeId, userId),
		staleTime: 60 * 60 * 24 * 1000,
	});

	const { data: statData } = useQuery<JindoStatisticProps[]>({
		queryKey: ["stat", challengeId, userId],
		queryFn: () => getChallengeRecordStatAPI(challengeId, userId),
	});

	const { data: histData } = useQuery<ChallengeRecordHistogramProps[]>({
		queryKey: ["hist", challengeId],
		queryFn: () => getChallengeMaxUserSimilarity(challengeId),
	});

	const [selectChart, setChartOption] = useState("line");
	const handleSelectChange = (option: string) => {
		setChartOption(option);
	};

	return (
		<section className="p-5">
			{data && (
				<>
					<ChallengeRecordTitle
						songTitle={data.songTitle}
						nickname={data.nickName}
						selectedOption={selectChart}
						onSelectChange={handleSelectChange}
					/>
					{selectChart === "line" &&
						(data.records.length === 0 ? (
							<section className="mx-10 my-20 text-center text-gray-500">
								아직 도전기록이 없어요
							</section>
						) : (
							<ChallengeRecordChart records={data.records} />
						))}

					{selectChart === "histogram" && (
						<ChallengeRecordHistogram records={histData} />
					)}
					<ChallengeRecordTable title="기록 보기" items={data.records} />

					{statData && <ChallengeStatisticsTable items={statData} />}
				</>
			)}
			{isLoading && (
				<>
					{" "}
					<ChallengeRecordSkeleton />
				</>
			)}
			{isError && <NotFound404 />}
		</section>
	);
}
