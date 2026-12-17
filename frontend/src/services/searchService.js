import { searchFile } from "./api";

export async function searchFiles(query) {
  if (!query || !query.trim()) {
    throw new Error("Enter a search term");
  }

  return searchFile(query);
}