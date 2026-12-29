import {FaVideo} from "react-icons/fa";
import {useRef, useState} from "react";
import {UploadIdleBoxProps} from "@/types/commons/Upload.ts";
import { useToast } from "@/hooks/use-toast";

export default function UploadIdleBox({onFileSelect}: UploadIdleBoxProps) {
    const fileInputRef = useRef<HTMLInputElement>(null);
    const [isDragging, setIsDragging] = useState(false);
    const { toast } = useToast();

    const validateFile = (file: File) => {
        // 파일 크기 체크 (500MB)
        if (file.size > 500 * 1024 * 1024) {
            toast({
                title: "파일 크기 초과",
                description: "파일 크기는 500MB를 초과할 수 없습니다.",
                variant: "destructive"
            });
            return false;
        }

        // 파일 형식 체크 (비디오 파일만 허용)
        if (!file.type.startsWith('video/')) {
            toast({
                title: "잘못된 파일 형식",
                description: "비디오 파일만 업로드 가능합니다.",
                variant: "destructive"
            });
            return false;
        }

        return true;
    };

    const handleFileChange = (event: React.ChangeEvent<HTMLInputElement>) => {
        const file = event.target.files?.[0];
        if (file && validateFile(file)) {
            onFileSelect(file);
        }
    };

    const handleDragOver = (e: React.DragEvent<HTMLDivElement>) => {
        e.preventDefault();
        setIsDragging(true);
    };

    const handleDragLeave = (e: React.DragEvent<HTMLDivElement>) => {
        e.preventDefault();
        setIsDragging(false);
    };

    const handleDrop = (e: React.DragEvent<HTMLDivElement>) => {
        e.preventDefault();
        setIsDragging(false);

        const file = e.dataTransfer.files[0];
        if (file && validateFile(file)) {
            onFileSelect(file);
        }
    };

    return (
        <div
            onDragOver={handleDragOver}
            onDragLeave={handleDragLeave}
            onDrop={handleDrop}
            className={`w-full h-[240px] p-8 rounded-2xl border-2 border-dashed 
                      ${isDragging ? 'border-[#14B8CF] bg-[#14B8CF]/10' : 'border-gray-300 bg-[#F7F7FA]'} 
                      flex flex-col items-center justify-center space-y-4 
                      transition-colors duration-200 dark:bg-gray-700`}
        >
            <input
                type="file"
                ref={fileInputRef}
                onChange={handleFileChange}
                accept="video/*"
                className="hidden"
            />
            <div className="w-16 h-16 flex items-center justify-center">
                <FaVideo className={`w-12 h-12 ${isDragging ? 'text-[#14B8CF]' : 'text-gray-400'}`}/>
            </div>
            <p className="text-[#9B9B9B] text-center font-semibold dark:text-gray-300">
                {isDragging ? '파일을 여기에 놓아주세요' : '최대 500MB 이하 비디오 파일 첨부 가능'}
            </p>
            <button
                type="button"
                onClick={() => fileInputRef.current?.click()}
                className="px-6 py-2 bg-[#14B8CF] text-white rounded-full hover:bg-[#00A89B] transition-colors dark:bg-[#0288a6]"
            >
                비디오 가져오기
            </button>
        </div>
    );
}
