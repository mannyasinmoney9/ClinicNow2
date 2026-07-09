package ng.clinicnow.backend.clinic;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "clinics")
public class Clinic {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String address;
    private String area;
    private String city;
    private String state;
    private String phone;
    private String imageUrl;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "clinic_services", joinColumns = @JoinColumn(name = "clinic_id"))
    @OrderColumn(name = "service_index")
    @Column(name = "service")
    private List<String> services = new ArrayList<>();

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "clinic_hmos", joinColumns = @JoinColumn(name = "clinic_id"))
    @OrderColumn(name = "hmo_index")
    @Column(name = "hmo")
    private List<String> acceptedHmos = new ArrayList<>();

    private String openHour = "08:00";
    private String closeHour = "18:00";
    private boolean isOpen24h = false;
    private int consultationFeeNaira = 1500;
    private int teleconsultFeeNaira = 800;
    private double rating = 0;
    private int reviewCount = 0;
    private int currentQueueLength = 0;
    private int estimatedWaitMinutes = 0;
    private boolean acceptsTeleconsult = true;
    private Double lat;
    private Double lng;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getArea() { return area; }
    public void setArea(String area) { this.area = area; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public String getState() { return state; }
    public void setState(String state) { this.state = state; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public List<String> getServices() { return services; }
    public void setServices(List<String> services) { this.services = services; }

    public List<String> getAcceptedHmos() { return acceptedHmos; }
    public void setAcceptedHmos(List<String> acceptedHmos) { this.acceptedHmos = acceptedHmos; }

    public String getOpenHour() { return openHour; }
    public void setOpenHour(String openHour) { this.openHour = openHour; }

    public String getCloseHour() { return closeHour; }
    public void setCloseHour(String closeHour) { this.closeHour = closeHour; }

    public boolean getIsOpen24h() { return isOpen24h; }
    public void setIsOpen24h(boolean isOpen24h) { this.isOpen24h = isOpen24h; }

    public int getConsultationFeeNaira() { return consultationFeeNaira; }
    public void setConsultationFeeNaira(int consultationFeeNaira) { this.consultationFeeNaira = consultationFeeNaira; }

    public int getTeleconsultFeeNaira() { return teleconsultFeeNaira; }
    public void setTeleconsultFeeNaira(int teleconsultFeeNaira) { this.teleconsultFeeNaira = teleconsultFeeNaira; }

    public double getRating() { return rating; }
    public void setRating(double rating) { this.rating = rating; }

    public int getReviewCount() { return reviewCount; }
    public void setReviewCount(int reviewCount) { this.reviewCount = reviewCount; }

    public int getCurrentQueueLength() { return currentQueueLength; }
    public void setCurrentQueueLength(int currentQueueLength) { this.currentQueueLength = currentQueueLength; }

    public int getEstimatedWaitMinutes() { return estimatedWaitMinutes; }
    public void setEstimatedWaitMinutes(int estimatedWaitMinutes) { this.estimatedWaitMinutes = estimatedWaitMinutes; }

    public boolean getAcceptsTeleconsult() { return acceptsTeleconsult; }
    public void setAcceptsTeleconsult(boolean acceptsTeleconsult) { this.acceptsTeleconsult = acceptsTeleconsult; }

    public Double getLat() { return lat; }
    public void setLat(Double lat) { this.lat = lat; }

    public Double getLng() { return lng; }
    public void setLng(Double lng) { this.lng = lng; }
}
