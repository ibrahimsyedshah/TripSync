export default function dateToString(date) {
    const tmpDate = new Date(date)
    return tmpDate.toLocaleString("en-US", { month: "long", year: "numeric" }).toUpperCase()
}