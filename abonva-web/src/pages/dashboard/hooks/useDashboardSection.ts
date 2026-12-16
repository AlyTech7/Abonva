import { useCallback } from "react";
import { useNavigate, useParams } from "react-router-dom";
import type { NavSection } from "../types";

const VALID_SECTIONS: NavSection[] = ["radar", "subs", "intel", "hogar", "ajustes"];

function isNavSection(value: string | undefined): value is NavSection {
  return value !== undefined && (VALID_SECTIONS as string[]).includes(value);
}

export function useDashboardSection() {
  const { section: sectionParam } = useParams<{ section: string }>();
  const navigate = useNavigate();

  const sectionInvalid = sectionParam !== undefined && !isNavSection(sectionParam);
  const section: NavSection = isNavSection(sectionParam) ? sectionParam : "radar";

  const setSection = useCallback(
    (next: NavSection) => {
      navigate(`/app/${next}`, { replace: false });
    },
    [navigate],
  );

  return { section, setSection, sectionInvalid };
}