package smart_event.model;

import smart_event.policy.GalleryAccessPolicy;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Holds the shared live gallery for one event. */
public class PhotoGallery {
    private final Event event;
    private final List<Photo> photos;
    private GalleryAccessPolicy accessPolicy;

    public PhotoGallery(Event event, List<Photo> photos, boolean accessRuleRequiresRegistration) {
        this.event = java.util.Objects.requireNonNull(event, "event");
        this.photos = new ArrayList<>(photos == null ? List.of() : photos);
        this.accessPolicy = GalleryAccessPolicy.of(accessRuleRequiresRegistration);
    }

    public Event getEvent() { return event; }
    public boolean isAccessRuleRequiresRegistration() { return accessPolicy.requiresRegistration(); }
    public void updateAccessRule(boolean requiresRegistration) {
        accessPolicy = GalleryAccessPolicy.of(requiresRegistration);
    }
    public void setAccessPolicy(GalleryAccessPolicy policy) {
        accessPolicy = java.util.Objects.requireNonNull(policy, "policy");
    }
    public List<Photo> listPublishedPhotos() {
        List<Photo> result = new ArrayList<>();
        for (Photo photo : photos)
            if (photo.getStatus() == PhotoStatus.PUBLISHED) result.add(photo);
        return Collections.unmodifiableList(result);
    }
    public boolean checkAccess(RegisteredGuest guest, EventRegistration registration) {
        if (!event.isGalleryVisible() || guest == null) return false;
        return accessPolicy.allows(event, guest, registration);
    }
    public void addPhoto(Photo photo) {
        if (photo == null || !photo.getEvent().equals(event))
            throw new IllegalArgumentException("Photo must belong to this event.");
        if (!photos.contains(photo)) photos.add(photo);
    }
}
