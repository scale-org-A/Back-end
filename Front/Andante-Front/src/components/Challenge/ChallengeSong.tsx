export default function ChallengeSong({ audioUrl }: { audioUrl: string }) {
	return (
		<div className="flex flex-col gap-4 p-5 border rounded-2xl dark:bg-gray-700">
			<div className="sm:flex items-center justify-between">
				<div className="font-bold dark:text-gray-200">음원</div>
				<span className="text-xs text-gray-600 dark:text-gray-400">
					* MIDI 파일을 기반으로 생성된 디지털 음원입니다.
				</span>
			</div>
			{/* <div className="flex items-center space-x-2">
				<Button onClick={handlePlay}>재생</Button>
				<Button onClick={handlePause}>일시정지</Button>
			</div> */}
			{/* eslint-disable-next-line jsx-a11y/media-has-caption */}
			<audio controls className="w-full ">
				<source src={audioUrl} type="audio/mpeg" />
				Your browser does not support the audio element.
			</audio>
		</div>
	);
}
