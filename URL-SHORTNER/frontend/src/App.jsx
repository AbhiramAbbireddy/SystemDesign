import { startTransition, useEffect, useState } from "react";

const API_BASE_URL = (import.meta.env.VITE_API_BASE_URL || "http://localhost:8080").replace(/\/$/, "");
const DEMO_URLS = ["openai.com", "github.com/features/actions", "spring.io/projects/spring-boot"];

function App() {
  const [longUrl, setLongUrl] = useState("");
  const [recentUrls, setRecentUrls] = useState([]);
  const [selectedCode, setSelectedCode] = useState("");
  const [analytics, setAnalytics] = useState(null);
  const [isSubmitting, setIsSubmitting] = useState(false);
  const [isLoadingList, setIsLoadingList] = useState(true);
  const [isLoadingAnalytics, setIsLoadingAnalytics] = useState(false);
  const [message, setMessage] = useState({ type: "", text: "" });

  useEffect(() => {
    loadUrls();
  }, []);

  useEffect(() => {
    if (!selectedCode && recentUrls.length > 0) {
      setSelectedCode(recentUrls[0].shortCode);
    }
  }, [recentUrls, selectedCode]);

  useEffect(() => {
    if (selectedCode) {
      loadAnalytics(selectedCode);
    }
  }, [selectedCode]);

  async function loadUrls() {
    setIsLoadingList(true);

    try {
      const response = await fetch(`${API_BASE_URL}/api/urls`);
      const data = await parseResponse(response);

      startTransition(() => {
        setRecentUrls(Array.isArray(data) ? data : []);
      });
    } catch (error) {
      setMessage({ type: "error", text: error.message || "Unable to load recent URLs." });
    } finally {
      setIsLoadingList(false);
    }
  }

  async function loadAnalytics(shortCode) {
    setIsLoadingAnalytics(true);

    try {
      const response = await fetch(`${API_BASE_URL}/api/urls/${shortCode}/analytics`);
      const data = await parseResponse(response);

      startTransition(() => {
        setAnalytics(data);
      });
    } catch (error) {
      setAnalytics(null);
      setMessage({ type: "error", text: error.message || "Unable to load analytics." });
    } finally {
      setIsLoadingAnalytics(false);
    }
  }

  async function handleSubmit(event) {
    event.preventDefault();

    if (!longUrl.trim()) {
      setMessage({ type: "error", text: "Paste a link to generate a short URL." });
      return;
    }

    setIsSubmitting(true);
    setMessage({ type: "", text: "" });

    try {
      const response = await fetch(`${API_BASE_URL}/api/urls`, {
        method: "POST",
        headers: {
          "Content-Type": "application/json"
        },
        body: JSON.stringify({ longUrl })
      });

      const created = await parseResponse(response);

      setLongUrl("");
      setMessage({ type: "success", text: "Short link created and ready to share." });

      startTransition(() => {
        setRecentUrls((current) => [created, ...current.filter((item) => item.shortCode !== created.shortCode)]);
        setSelectedCode(created.shortCode);
      });
    } catch (error) {
      setMessage({ type: "error", text: error.message || "Could not create short URL." });
    } finally {
      setIsSubmitting(false);
    }
  }

  async function handleCopy(value) {
    try {
      await navigator.clipboard.writeText(value);
      setMessage({ type: "success", text: "Short link copied to clipboard." });
    } catch {
      setMessage({ type: "error", text: "Clipboard access was blocked by the browser." });
    }
  }

  const totalLinks = recentUrls.length;
  const totalClicks = recentUrls.reduce((sum, item) => sum + (item.totalClicks || 0), 0);
  const selectedShortUrl = analytics?.shortUrl || recentUrls.find((item) => item.shortCode === selectedCode)?.shortUrl;
  const peakCount = Math.max(...(analytics?.clicksTimeline?.map((item) => item.count) || [1]));

  return (
    <div className="page-shell">
      <div className="ambient ambient-one" />
      <div className="ambient ambient-two" />

      <main className="layout">
        <section className="hero">
          <div className="eyebrow">Kafka + Redis + Spring Boot + React</div>
          <h1>Short links that look polished and feel production-ready.</h1>
          <p className="hero-copy">
            This frontend turns your backend into a proper product surface with fast creation, clean sharing,
            recent-link management, and simple click analytics.
          </p>

          <div className="hero-stats">
            <StatCard label="Recent links" value={String(totalLinks).padStart(2, "0")} />
            <StatCard label="Tracked clicks" value={String(totalClicks).padStart(2, "0")} />
            <StatCard label="Redirect host" value={API_BASE_URL.replace(/^https?:\/\//, "")} />
          </div>

          <form className="link-form glass-card" onSubmit={handleSubmit}>
            <label htmlFor="longUrl">Drop in a long URL</label>
            <div className="input-row">
              <input
                id="longUrl"
                type="text"
                value={longUrl}
                onChange={(event) => setLongUrl(event.target.value)}
                placeholder="https://your-very-long-link.com/campaign/spring-launch"
              />
              <button type="submit" disabled={isSubmitting}>
                {isSubmitting ? "Creating..." : "Shorten URL"}
              </button>
            </div>

            <div className="demo-row">
              {DEMO_URLS.map((item) => (
                <button key={item} type="button" className="chip" onClick={() => setLongUrl(item)}>
                  {item}
                </button>
              ))}
            </div>

            {message.text ? <p className={`message ${message.type}`}>{message.text}</p> : null}
          </form>
        </section>

        <section className="content-grid">
          <article className="panel glass-card">
            <div className="panel-header">
              <div>
                <p className="panel-label">Link library</p>
                <h2>Recent shortened URLs</h2>
              </div>
              <button type="button" className="ghost-button" onClick={loadUrls}>
                Refresh
              </button>
            </div>

            {isLoadingList ? <p className="empty-state">Loading your recent URLs...</p> : null}

            {!isLoadingList && recentUrls.length === 0 ? (
              <p className="empty-state">Create your first short link to populate this dashboard.</p>
            ) : null}

            <div className="link-list">
              {recentUrls.map((item) => (
                <button
                  key={item.shortCode}
                  type="button"
                  className={`link-card ${selectedCode === item.shortCode ? "active" : ""}`}
                  onClick={() => setSelectedCode(item.shortCode)}
                >
                  <div className="link-card-top">
                    <span className="short-code">{item.shortCode}</span>
                    <span className="click-badge">{item.totalClicks || 0} clicks</span>
                  </div>
                  <strong>{item.shortUrl}</strong>
                  <p title={item.longUrl}>{item.longUrl}</p>
                </button>
              ))}
            </div>
          </article>

          <article className="panel glass-card analytics-panel">
            <div className="panel-header">
              <div>
                <p className="panel-label">Analytics snapshot</p>
                <h2>{selectedCode ? `Insights for ${selectedCode}` : "Choose a link"}</h2>
              </div>
            </div>

            {isLoadingAnalytics ? <p className="empty-state">Pulling click activity...</p> : null}

            {!isLoadingAnalytics && !analytics ? (
              <p className="empty-state">Select a shortened URL to see sharing-ready actions and click activity.</p>
            ) : null}

            {analytics ? (
              <>
                <div className="detail-card">
                  <p className="detail-label">Short URL</p>
                  <a href={selectedShortUrl} target="_blank" rel="noreferrer">
                    {selectedShortUrl}
                  </a>
                  <p className="detail-long-url">{analytics.longUrl}</p>

                  <div className="detail-actions">
                    <button type="button" onClick={() => handleCopy(analytics.shortUrl)}>
                      Copy link
                    </button>
                    <a href={analytics.shortUrl} target="_blank" rel="noreferrer">
                      Open
                    </a>
                  </div>
                </div>

                <div className="mini-stats">
                  <div>
                    <span>Total clicks</span>
                    <strong>{analytics.totalClicks || 0}</strong>
                  </div>
                  <div>
                    <span>Created at</span>
                    <strong>{formatDateTime(analytics.createdAt)}</strong>
                  </div>
                </div>

                <div className="timeline">
                  {(analytics.clicksTimeline || []).length === 0 ? (
                    <p className="empty-state">No click data yet. Open the short link once and the chart will wake up.</p>
                  ) : (
                    analytics.clicksTimeline.map((point) => (
                      <div key={point.timeBucket} className="timeline-row">
                        <div className="timeline-meta">
                          <span>{formatBucket(point.timeBucket)}</span>
                          <strong>{point.count}</strong>
                        </div>
                        <div className="timeline-bar-shell">
                          <div
                            className="timeline-bar"
                            style={{ width: `${Math.max((point.count / peakCount) * 100, 8)}%` }}
                          />
                        </div>
                      </div>
                    ))
                  )}
                </div>
              </>
            ) : null}
          </article>
        </section>
      </main>
    </div>
  );
}

function StatCard({ label, value }) {
  return (
    <div className="stat-card glass-card">
      <span>{label}</span>
      <strong>{value}</strong>
    </div>
  );
}

async function parseResponse(response) {
  const text = await response.text();
  let data = null;

  if (text) {
    try {
      data = JSON.parse(text);
    } catch {
      data = { message: text };
    }
  }

  if (!response.ok) {
    throw new Error(data?.message || "Request failed.");
  }

  return data;
}

function formatDateTime(value) {
  if (!value) {
    return "N/A";
  }

  return new Date(value).toLocaleString();
}

function formatBucket(value) {
  if (!value) {
    return "";
  }

  return new Date(value).toLocaleString([], {
    month: "short",
    day: "numeric",
    hour: "numeric",
    minute: "2-digit"
  });
}

export default App;
