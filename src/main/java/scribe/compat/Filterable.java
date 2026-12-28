package scribe.compat;

import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;
import org.jspecify.annotations.Nullable;

/** 1.20.1 equivalent of 26.3's Filterable, carrying the raw text plus its optional filtered form. */
public record Filterable<T>(T raw, @Nullable T filtered) {
	public static <T> Filterable<T> passThrough(T value) {
		return new Filterable<>(value, value);
	}

	public static <T> Filterable<T> of(T raw, @Nullable T filtered) {
		return new Filterable<>(raw, filtered);
	}

	public Optional<T> filteredOptional() {
		return Optional.ofNullable(this.filtered);
	}

	public <R> Filterable<R> map(Function<? super T, ? extends R> mapper) {
		return new Filterable<>(mapper.apply(this.raw), this.filtered == null ? null : mapper.apply(this.filtered));
	}

	@Override
	public boolean equals(Object object) {
		return object instanceof Filterable<?> other && Objects.equals(this.raw, other.raw) && Objects.equals(this.filtered, other.filtered);
	}

	@Override
	public int hashCode() {
		return Objects.hash(this.raw, this.filtered);
	}
}