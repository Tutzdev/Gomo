import atacadao from "@/assets/markets/atacadao.svg";
import bramil from "@/assets/markets/bramil.webp";
import doisIrmaos from "@/assets/markets/dois-irmaos.webp";
import hortifruti from "@/assets/markets/hortifruti.webp";
import nagumo from "@/assets/markets/nagumo.webp";
import padrao from "@/assets/markets/padrao.webp";
import pame from "@/assets/markets/pame.webp";
import perola from "@/assets/markets/perola.webp";
import prezunic from "@/assets/markets/prezunic.webp";
import princesa from "@/assets/markets/princesa.webp";
import rezende from "@/assets/markets/rezende.webp";
import royal from "@/assets/markets/royal.webp";
import samsClub from "@/assets/markets/sams-club.svg";
import spani from "@/assets/markets/spani.webp";
import supermarket from "@/assets/markets/supermarket.webp";
import ville from "@/assets/markets/ville.webp";

type MarketLogo = {
  kind: "wordmark" | "mark";
  src: string;
  scale?: number;
  light?: boolean;
};

const LOGOS: Record<string, MarketLogo> = {
  "2 irmaos hortifruti": { kind: "mark", src: doisIrmaos, scale: 1.25 },
  "acougue padrao": { kind: "wordmark", src: padrao, scale: 1.45 },
  "acougue rezende": { kind: "mark", src: rezende, scale: 1.2 },
  atacadao: { kind: "mark", src: atacadao },
  bramil: { kind: "mark", src: bramil },
  hortifruti: { kind: "wordmark", src: hortifruti, scale: 1.45 },
  nagumo: { kind: "wordmark", src: nagumo, light: true, scale: 0.9 },
  pame: { kind: "wordmark", src: pame, light: true, scale: 0.8 },
  perola: { kind: "wordmark", src: perola, scale: 1.1 },
  prezunic: { kind: "wordmark", src: prezunic, scale: 1.45 },
  princesa: { kind: "wordmark", src: princesa, scale: 1.3 },
  "royal supermercados": { kind: "wordmark", src: royal, scale: 1.3 },
  "sam's club": { kind: "wordmark", src: samsClub, scale: 0.75 },
  spani: { kind: "wordmark", src: spani, scale: 1.05 },
  supermarket: { kind: "wordmark", src: supermarket, scale: 1.2 },
  ville: { kind: "wordmark", src: ville, scale: 1.1 },
};

export function marketLogo(chainName: string): MarketLogo | null {
  return LOGOS[normalize(chainName)] ?? null;
}

function normalize(name: string) {
  return name.normalize("NFD").replace(/[̀-ͯ]/g, "").trim().toLowerCase();
}
