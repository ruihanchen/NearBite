export default function Spinner() {
    return (
        <div role="status" aria-label="Loading" className="flex justify-center items-center py-12">
            <div className="w-8 h-8 border-3 border-stone-200 border-t-orange-600 rounded-full animate-spin" />
            <span className="sr-only">Loading...</span>
        </div>
    )
}