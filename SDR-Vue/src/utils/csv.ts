import Papa from 'papaparse'
import { saveAs } from 'file-saver'

export function toCsv<T extends Record<string, any>>(rows: T[], columns: string[]) {
  const data = rows.map((r) => columns.map((c) => r[c] ?? ''))
  const csv = Papa.unparse({
    fields: columns,
    data
  })
  return csv
}

export function parseCsv(file: File): Promise<{ fields: string[]; data: string[][] }> {
  return new Promise((resolve, reject) => {
    Papa.parse<string[]>(file, {
      complete: (results) => {
        const fields = results.data[0] as string[]
        const data = (results.data.slice(1) as string[][]).filter((r) => r.length && r.some((x) => `${x}`.trim().length > 0))
        resolve({ fields, data })
      },
      error: (err) => reject(err),
      skipEmptyLines: true
    })
  })
}

export function downloadText(filename: string, text: string) {
  // Add BOM (\uFEFF) to ensure Excel recognizes the encoding as UTF-8
  const blob = new Blob(['\uFEFF' + text], { type: 'text/csv;charset=utf-8' })
  saveAs(blob, filename)
}