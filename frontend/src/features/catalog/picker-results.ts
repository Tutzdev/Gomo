// O resultado da busca anterior continua na tela, mas não pode ser escolhido.
export function resultsMatchTypedSearch(typed: string, searched: string, previousResults: boolean) {
  return typed.trim() === searched && !previousResults;
}
