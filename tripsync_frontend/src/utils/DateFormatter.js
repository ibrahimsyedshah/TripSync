export default function dateToString(date) {
    if (date) {
        const tmpDate = new Date(date)
        return tmpDate.toLocaleString("en-US", { month: "long", year: "numeric" }).toUpperCase() || "TBA"
    }
}