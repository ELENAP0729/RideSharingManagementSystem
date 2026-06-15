import { useState } from "react";
import { useForm, Controller } from "react-hook-form";
import { z } from "zod";
import { zodResolver } from "@hookform/resolvers/zod";
import clsx from "classnames";
import { apiClientObject } from "../tokenManagement.ts";


const BASE_URL = process.env.REACT_APP_API_BASE_URL;

const userSchema = z.object({
  firstName: z.string().min(2, "First name must be at least 2 characters"),
  lastName: z.string().min(2, "Last name must be at least 2 characters"),
  email: z.string().email("Invalid email address"),
  password: z
    .string()
    .min(8, "Password must be at least 8 characters")
    .regex(/[A-Z]/, "Password must contain at least one uppercase letter")
    .regex(/[a-z]/, "Password must contain at least one lowercase letter")
    .regex(/[0-9]/, "Password must contain at least one number")
    .regex(/[^A-Za-z0-9]/, "Password must contain at least one special character"),
  role: z.enum(["Rider", "Driver"], {
    errorMap: () => ({ message: "Please select a role" }),
  }),
});

type FormValues = z.infer<typeof userSchema>;

export function UserRegistration() {
  const [loading, setLoading] = useState(false);
  const [serverError, setServerError] = useState<string | null>(null);
  const [success, setSuccess] = useState(false);

  const {
    control,
    handleSubmit,
    reset,
    formState: { errors, isSubmitting },
  } = useForm<FormValues>({
    resolver: zodResolver(userSchema),
    defaultValues: {
      firstName: "",
      lastName: "",
      email: "",
      password: "",
      role: "Rider",
    },
    mode: "onChange",
  });

  const onSubmit = async (data: FormValues) => {
    setLoading(true);
    setServerError(null);
    setSuccess(false);

    try {
      const payload = {
        firstName: data.firstName,
        lastName: data.lastName,
        email: data.email,
        password: data.password,
        roleType: data.role.toLowerCase(), // backend expects lowercase
      };

      const response = await fetch(`${BASE_URL}/register`, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
      },
      body: JSON.stringify(payload),
      });


      setSuccess(true);
      reset();
      setTimeout(() => setSuccess(false), 3000);
    } catch (err: any) {
      const msg =
        err?.response?.data?.message ||
        err?.message ||
        "Registration failed. Please try again.";
      setServerError(msg);
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="container">
      <div className="card">
        <h1>User Registration</h1>
        <p>Fill in the details below to create your account.</p>

        {serverError && <div className="alert error">❌ {serverError}</div>}
        {success && (
          <div className="alert success">✅ Account created successfully!</div>
        )}

        <form onSubmit={handleSubmit(onSubmit)} noValidate>
          {/* First Name */}
          <Controller
            name="firstName"
            control={control}
            render={({ field }) => (
              <div className="field">
                <label>First Name</label>
                <input
                  type="text"
                  {...field}
                  aria-invalid={!!errors.firstName}
                  className={clsx({ invalid: !!errors.firstName })}
                />
                {errors.firstName && (
                  <span className="err">{errors.firstName.message}</span>
                )}
              </div>
            )}
          />

          {/* Last Name */}
          <Controller
            name="lastName"
            control={control}
            render={({ field }) => (
              <div className="field">
                <label>Last Name</label>
                <input
                  type="text"
                  {...field}
                  aria-invalid={!!errors.lastName}
                  className={clsx({ invalid: !!errors.lastName })}
                />
                {errors.lastName && (
                  <span className="err">{errors.lastName.message}</span>
                )}
              </div>
            )}
          />

          {/* Email */}
          <Controller
            name="email"
            control={control}
            render={({ field }) => (
              <div className="field">
                <label>Email</label>
                <input
                  type="email"
                  {...field}
                  aria-invalid={!!errors.email}
                  className={clsx({ invalid: !!errors.email })}
                />
                {errors.email && (
                  <span className="err">{errors.email.message}</span>
                )}
              </div>
            )}
          />

          {/* Password */}
          <Controller
            name="password"
            control={control}
            render={({ field }) => (
              <div className="field">
                <label>Password</label>
                <input
                  type="password"
                  {...field}
                  aria-invalid={!!errors.password}
                  className={clsx({ invalid: !!errors.password })}
                />
                {errors.password && (
                  <span className="err">{errors.password.message}</span>
                )}
              </div>
            )}
          />

          {/* Role */}
          <Controller
            name="role"
            control={control}
            render={({ field }) => (
              <div className="field">
                <label>Role</label>
                <select
                  {...field}
                  aria-invalid={!!errors.role}
                  className={clsx({ invalid: !!errors.role })}
                >
                  <option value="Rider">Rider</option>
                  <option value="Driver">Driver</option>
                </select>
                {errors.role && (
                  <span className="err">{errors.role.message}</span>
                )}
              </div>
            )}
          />

          <div className="actions">
            <button type="submit" disabled={isSubmitting || loading}>
              {isSubmitting || loading ? "Registering..." : "Register"}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
}
