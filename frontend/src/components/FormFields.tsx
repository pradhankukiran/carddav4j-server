type TextInputProps = {
  id: string;
  name: string;
  label: string;
  type?: string;
  defaultValue?: string;
  value?: string;
  hint?: string;
  required?: boolean;
  autoComplete?: string;
  onChange?: (value: string) => void;
};

export function TextInput({
  id,
  name,
  label,
  type = "text",
  defaultValue,
  value,
  hint,
  required,
  autoComplete,
  onChange,
}: TextInputProps) {
  return (
    <div className="govuk-form-group">
      <label className="govuk-label" htmlFor={id}>
        {label}
      </label>
      {hint ? (
        <div id={`${id}-hint`} className="govuk-hint">
          {hint}
        </div>
      ) : null}
      <input
        className="govuk-input"
        id={id}
        name={name}
        type={type}
        defaultValue={defaultValue}
        value={value}
        required={required}
        autoComplete={autoComplete}
        aria-describedby={hint ? `${id}-hint` : undefined}
        onChange={onChange ? (event) => onChange(event.target.value) : undefined}
      />
    </div>
  );
}

type TextareaInputProps = {
  id: string;
  name: string;
  label: string;
  defaultValue?: string;
  value?: string;
  rows?: number;
  onChange?: (value: string) => void;
};

export function TextareaInput({
  id,
  name,
  label,
  defaultValue,
  value,
  rows = 5,
  onChange,
}: TextareaInputProps) {
  return (
    <div className="govuk-form-group">
      <label className="govuk-label" htmlFor={id}>
        {label}
      </label>
      <textarea
        className="govuk-textarea"
        id={id}
        name={name}
        rows={rows}
        defaultValue={defaultValue}
        value={value}
        onChange={onChange ? (event) => onChange(event.target.value) : undefined}
      />
    </div>
  );
}
