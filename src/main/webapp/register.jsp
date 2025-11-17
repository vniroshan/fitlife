<!DOCTYPE html>
<html>
  <head>
    <title>Register</title>
    <link
      rel="stylesheet"
      href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css"
    />
    <style>
      body {
        background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
        min-height: 100vh;
      }
    </style>
  </head>
  <body>
    <nav class="navbar navbar-expand-lg navbar-dark bg-dark">
      <div class="container">
        <a class="navbar-brand" href="home">
          <i class="bi bi-heart-pulse"></i> FitLife
        </a>
        <button
          class="navbar-toggler"
          type="button"
          data-bs-toggle="collapse"
          data-bs-target="#navbarNav"
        >
          <span class="navbar-toggler-icon"></span>
        </button>
        <div class="collapse navbar-collapse" id="navbarNav">
          <ul class="navbar-nav ms-auto">
            <li class="nav-item">
              <a class="nav-link" href="home">
                <i class="bi bi-house-door"></i> Home
              </a>
            </li>
            <li class="nav-item">
              <a class="nav-link active" href="login.jsp">
                <i class="bi bi-box-arrow-right"></i> Login
              </a>
            </li>
          </ul>
        </div>
      </div>
    </nav>
    <div class="container mt-5">
      <div class="row justify-content-center">
        <div class="col-md-6">
          <div class="card shadow">
            <div class="card-body">
              <h2 class="card-title mb-4 text-center">Register</h2>
              <form action="register" method="post">
                <div class="mb-3">
                  <label>Full Name *</label>
                  <input
                    type="text"
                    name="name"
                    class="form-control"
                    placeholder="John Doe"
                    required
                  />
                </div>
                <div class="mb-3">
                  <label>Email *</label>
                  <input
                    type="email"
                    name="email"
                    class="form-control"
                    placeholder="your@email.com"
                    required
                  />
                </div>
                <div class="mb-3">
                  <label>Password *</label>
                  <input
                    type="password"
                    name="password"
                    class="form-control"
                    minlength="6"
                    required
                  />
                </div>
                <div class="row">
                  <div class="col-md-6 mb-3">
                    <label>Age</label>
                    <input
                      type="number"
                      name="age"
                      class="form-control"
                      placeholder="25"
                      min="1"
                      max="120"
                    />
                  </div>
                  <div class="col-md-6 mb-3">
                    <label>Gender</label>
                    <select name="gender" class="form-select">
                      <option value="">Select</option>
                      <option value="male">Male</option>
                      <option value="female">Female</option>
                      <option value="other">Other</option>
                    </select>
                  </div>
                </div>
                <div class="row">
                  <div class="col-md-6 mb-3">
                    <label>Height (cm)</label>
                    <input
                      type="number"
                      name="height"
                      class="form-control"
                      placeholder="170"
                      step="0.1"
                    />
                  </div>
                  <div class="col-md-6 mb-3">
                    <label>Weight (kg)</label>
                    <input
                      type="number"
                      name="weight"
                      class="form-control"
                      placeholder="70"
                      step="0.1"
                    />
                  </div>
                </div>
                <button type="submit" class="btn btn-primary w-100">
                  Register
                </button>
                <a href="login.jsp" class="btn btn-link w-100">Already have an account? Login</a>
              </form>
            </div>
          </div>
        </div>
      </div>
    </div>
  </body>
</html>
