import BadgeList from "@/components/Badge/BadgeList.tsx";

export default function Badges() {
    return (
        <div className="flex flex-col gap-9 pt-10 pb-5 border-[#F1F1F2]">
            <div className="flex flex-col text-center">
                <div className="font-bold text-[28px]">획득 뱃지</div>
                <div className="font-semibold text-[#9B9B9B] text-[12px]">음악과 함께한 모든 순간의 기록을 확인해 보세요.</div>
            </div>
            <BadgeList/>
        </div>
    );
}
