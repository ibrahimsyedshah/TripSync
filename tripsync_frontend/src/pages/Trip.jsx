import React from "react";

export default function Trip() {
  return (
    <>

      <style>{
          `.nav-pills .nav-link.active {
            background-color: #e0e0e0 !important;
            color: black !important;
          }`}
      </style>

      <div className="container" style={{ marginTop: "200px" }}>
        <div className="row justify-content-center">
          {/* Responsive max width wrapper */}
          <div className="col-12 col-md-10 col-lg-9 col-xl-8">
            <div className="row g-4" style={{ height: "430px" }}>
              {/* Sidebar (full width on mobile, column on md+) */}
              <div className="col-12 col-md-2 p-0" style={{ backgroundColor: "#f5f5f5" }}>
                <h5 className="mb-3 pt-3 ps-2">Trip Planner</h5>
                <ul
                  className="nav nav-pills flex-md-column gap-2"
                  id="tripTabs"
                  role="tablist"
                >
                  <li className="nav-item" role="presentation">
                    <button
                      className="nav-link w-100 active text-dark rounded-0"
                      id="itinerary-tab"
                      data-bs-toggle="pill"
                      data-bs-target="#itinerary"
                      type="button"
                      role="tab"
                    >
                      Itinerary
                    </button>
                  </li>
                  <li className="nav-item" role="presentation">
                    <button
                      className="nav-link w-100 text-dark rounded-0"
                      id="expenses-tab"
                      data-bs-toggle="pill"
                      data-bs-target="#expenses"
                      type="button"
                      role="tab"
                    >
                      Expenses
                    </button>
                  </li>
                  <li className="nav-item" role="presentation">
                    <button
                      className="nav-link w-100 text-dark rounded-0"
                      id="expenses-tab"
                      data-bs-toggle="pill"
                      data-bs-target="#calendar"
                      type="button"
                      role="tab"
                    >
                      Calendar
                    </button>
                  </li>
                  <li className="nav-item" role="presentation">
                    <button
                      className="nav-link w-100 text-dark rounded-0"
                      id="expenses-tab"
                      data-bs-toggle="pill"
                      data-bs-target="#comments"
                      type="button"
                      role="tab"
                    >
                      Comment
                    </button>
                  </li>
                </ul>
              </div>

              {/* Tab content (full width on mobile, right pane on md+) */}
              <div className="col-12 col-md-8">
                <div className="tab-content" id="tripTabsContent">
                  <div
                    className="tab-pane fade show active"
                    id="itinerary"
                    role="tabpanel"
                    aria-labelledby="itinerary-tab"
                  >
                    <h1>Itinerary</h1>
                  </div>
                  <div
                    className="tab-pane fade"
                    id="expenses"
                    role="tabpanel"
                    aria-labelledby="expenses-tab"
                  >
                    <h1>Expenses</h1>
                  </div>
                  <div
                    className="tab-pane fade"
                    id="calendar"
                    role="tabpanel"
                    aria-labelledby="calendar-tab"
                  >
                    <h1>Calendar</h1>
                  </div>
                  <div
                    className="tab-pane fade"
                    id="comments"
                    role="tabpanel"
                    aria-labelledby="comments-tab"
                  >
                    <h1>Comments</h1>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div> 
      </div>
    </>
  )
}