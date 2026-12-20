package dev.astro.commonground;

/** Added to WorldCreationUiState: whether the new world goes into the shared folder. */
public interface SharedCreateToggle {
	boolean commonground$isShared();

	void commonground$setShared(boolean shared);
}
