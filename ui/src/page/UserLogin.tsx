import { useState } from 'react';
import { useForm, Controller } from 'react-hook-form';
import { z } from 'zod';
import { zodResolver } from '@hookform/resolvers/zod';
import clsx from 'classnames';
import { useNavigate } from 'react-router-dom';
import { apiClientObject, getRoleType, setRoleType } from '../tokenManagement.ts';


// Zod schema for login form validation
const loginSchema = z.object({
    email: z.string().email('Invalid email address'),
    password: z.string().min(1, 'Password is required'),
    role: z.enum(['driver', 'rider'], { message: 'Please select a role' }),
});

type LoginFormValues = z.infer<typeof loginSchema>;

export function LoginPage() {
    const [loading, setLoading] = useState(false);
    const [serverError, setServerError] = useState(null as string | null);

    const navigate = useNavigate();

    const {
        control,
        handleSubmit,
        reset,
        formState: { errors, isSubmitting },
    } = useForm<LoginFormValues>({
        resolver: zodResolver(loginSchema),
        defaultValues: { email: '', password: '', role: 'rider' },
        mode: 'onChange',
    });

    const onSubmit = async (data: LoginFormValues) => {
        setLoading(true);
        setServerError(null);

        try {
            await apiClientObject.login(data.email, data.password);
            console.log('Logged in:', data);
            
            setRoleType(data.role);
            console.log(`set roletype: ${getRoleType()}`);
            if (data.role === 'driver') {
                navigate('/driver');          
            } else if (data.role === 'rider') {
                navigate('/rider');
            }

            reset();
        } catch (err: any) {
            const msg = err?.response?.data?.message || err?.message || 'Login failed. Please try again.';
            setServerError(msg);
        } finally {
            setLoading(false);
        }
    };

    const handleRegisterClick = () => navigate('/register');

    return (
        <div className="container">
            <div className="card">
                <h1>Login</h1>
                <p>Please enter your credentials to access your account.</p>

                {serverError && <div className="alert error">❌ {serverError}</div>}

                <form onSubmit={handleSubmit(onSubmit)} noValidate>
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
                                {errors.email && <span className="err">{errors.email.message}</span>}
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
                                {errors.password && <span className="err">{errors.password.message}</span>}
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
                                    <option value="rider">Rider</option>
                                    <option value="driver">Driver</option>
                                </select>
                                {errors.role && <span className="err">{errors.role.message}</span>}
                            </div>
                        )}
                    />

                    <div className="actions">
                        <button type="submit" disabled={isSubmitting}>
                            {isSubmitting ? 'Logging in...' : 'Login'}
                        </button>
                    </div>
                </form>

                <div className="field" style={{ justifyContent: 'center', marginTop: '16px' }}>
                    <button type="button" className="btn ghost" onClick={handleRegisterClick} style={{ fontSize: '14px', padding: '8px 16px' }}>
                        Don't have an account? Register
                    </button>
                </div>
            </div>
        </div>
    );
}

