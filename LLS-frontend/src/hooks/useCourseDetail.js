import { useEffect, useState } from "react";
import { API } from "../lib/api";

export function useCourseDetail(courseId) {
  const [detail, setDetail] = useState(null);
  const [isLoading, setIsLoading] = useState(true);
  const [error, setError] = useState(null);

  useEffect(() => {
    const numericId = Number(courseId);
    if (!courseId || Number.isNaN(numericId)) {
      setError("Invalid course id.");
      setDetail(null);
      setIsLoading(false);
      return;
    }

    let ignore = false;
    setIsLoading(true);
    setError(null);

    API.getCourseDetail(numericId)
      .then((data) => {
        if (!ignore) {
          setDetail(data ?? null);
        }
      })
      .catch((err) => {
        if (!ignore) {
          setError(err.message || "Failed to load course details.");
          setDetail(null);
        }
      })
      .finally(() => {
        if (!ignore) {
          setIsLoading(false);
        }
      });

    return () => {
      ignore = true;
    };
  }, [courseId]);

  return { detail, isLoading, error };
}
