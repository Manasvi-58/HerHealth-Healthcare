
package com.core2web.services.ai_services;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * AI Service - Provides mood-based suggestions
 * Currently uses smart fallback logic (no external API needed)
 * You can integrate OpenAI/Gemini API here later
 */
public class AiServicemood {

    // ============ INNER CLASSES ============
    public static class SongSuggestion {
        public String title;
        public String artist;
        public String reason;

        public SongSuggestion(String title, String artist, String reason) {
            this.title = title;
            this.artist = artist;
            this.reason = reason;
        }
    }

    public static class MovieSuggestion {
        public String title;
        public String genre;
        public String reason;

        public MovieSuggestion(String title, String genre, String reason) {
            this.title = title;
            this.genre = genre;
            this.reason = reason;
        }
    }

    public static class YoutubeSuggestion {
        public String title;
        public String category;
        public String reason;

        public YoutubeSuggestion(String title, String category, String reason) {
            this.title = title;
            this.category = category;
            this.reason = reason;
        }
    }

    public static class MoodAIResult {
        public int score = 7;
        public String moodSummary = "";
        public List<String> wellnessTips = new ArrayList<>();
        public List<SongSuggestion> songs = new ArrayList<>();
        public List<MovieSuggestion> movies = new ArrayList<>();
        public List<YoutubeSuggestion> youtubeVideos = new ArrayList<>();
    }

    // ============ MAIN METHOD ============
    public MoodAIResult getSuggestionsForMood(String mood, String context) {
        MoodAIResult result = new MoodAIResult();
        String moodLower = mood.toLowerCase();

        // Set score & summary
        switch (moodLower) {
            case "happy":
                result.score = 9;
                result.moodSummary = "You're radiating positive energy today! Keep the momentum going with joyful activities.";
                break;
            case "calm":
                result.score = 8;
                result.moodSummary = "A peaceful state of mind is great for hormonal balance. Enjoy this serene moment.";
                break;
            case "tired":
                result.score = 5;
                result.moodSummary = "Fatigue is common with thyroid/PCOS. Gentle movement and rest can help restore energy.";
                break;
            case "stressed":
                result.score = 4;
                result.moodSummary = "Stress impacts hormone health. Let's try some calming techniques to bring balance.";
                break;
            case "anxious":
                result.score = 4;
                result.moodSummary = "Anxiety is manageable. Grounding exercises and mindful breathing can help you center.";
                break;
            case "sad":
                result.score = 3;
                result.moodSummary = "It's okay to feel low. Self-compassion and gentle care can lift your spirits.";
                break;
            case "angry":
                result.score = 4;
                result.moodSummary = "Anger is a signal. Channel it constructively through movement or expression.";
                break;
            default:
                result.score = 6;
                result.moodSummary = "Every emotion is valid. Let's find what serves you best right now.";
        }

        // Wellness Tips
        result.wellnessTips = getWellnessTips(moodLower);

        // Songs
        result.songs = getSongs(moodLower);

        // Movies
        result.movies = getMovies(moodLower);

        // YouTube Videos
        result.youtubeVideos = getYoutubeVideos(moodLower);

        return result;
    }

    // ============ WELLNESS TIPS ============
    private List<String> getWellnessTips(String mood) {
        switch (mood) {
            case "happy":
                return Arrays.asList(
                    "Share your positive energy — call a loved one or write in a gratitude journal.",
                    "Enjoy a nutrient-rich meal with leafy greens to support thyroid function.",
                    "Take a 20-minute walk outside to boost vitamin D and mood."
                );
            case "calm":
                return Arrays.asList(
                    "Practice 10 minutes of deep breathing to maintain this peaceful state.",
                    "Drink herbal tea (chamomile or spearmint) — great for PCOS hormone balance.",
                    "Journal about what's bringing you peace today."
                );
            case "tired":
                return Arrays.asList(
                    "Check thyroid symptoms — fatigue may need TSH review.",
                    "Try gentle yoga poses like Child's Pose or Legs-Up-The-Wall.",
                    "Hydrate with water + lemon; avoid sugary energy drinks.",
                    "Consider a 20-minute power nap if possible."
                );
            case "stressed":
                return Arrays.asList(
                    "Try the 4-7-8 breathing technique to lower cortisol immediately.",
                    "High cortisol worsens PCOS — take a 5-minute break from screens.",
                    "Practice progressive muscle relaxation.",
                    "Talk to someone you trust about what's weighing on you."
                );
            case "anxious":
                return Arrays.asList(
                    "Use the 5-4-3-2-1 grounding technique (5 see, 4 touch, 3 hear, 2 smell, 1 taste).",
                    "Limit caffeine — it can worsen anxiety and thyroid symptoms.",
                    "Try box breathing: inhale 4s, hold 4s, exhale 4s, hold 4s.",
                    "Gentle stretching or walking releases nervous energy."
                );
            case "sad":
                return Arrays.asList(
                    "Reach out to a friend or family member — connection heals.",
                    "Omega-3 rich foods (walnuts, flaxseed) support mood.",
                    "Get 15 minutes of sunlight to boost serotonin.",
                    "Consider journaling your feelings without judgment."
                );
            case "angry":
                return Arrays.asList(
                    "Physical release helps — try brisk walking or shadow boxing.",
                    "Write down your feelings, then tear up the paper.",
                    "Cold water on your face activates the calming vagus nerve.",
                    "Once calm, identify the trigger and address it constructively."
                );
            default:
                return Arrays.asList(
                    "Practice mindful breathing for 5 minutes.",
                    "Stay hydrated and eat balanced meals.",
                    "Move your body gently — even 10 minutes helps.",
                    "Connect with someone who supports you."
                );
        }
    }

    // ============ SONGS ============
    private List<SongSuggestion> getSongs(String mood) {
        List<SongSuggestion> songs = new ArrayList<>();
        switch (mood) {
            case "happy":
                songs.add(new SongSuggestion("Happy", "Pharrell Williams", "Instant mood lifter"));
                songs.add(new SongSuggestion("Good as Hell", "Lizzo", "Empowering self-love anthem"));
                songs.add(new SongSuggestion("Walking on Sunshine", "Katrina & The Waves", "Pure joy in music"));
                break;
            case "calm":
                songs.add(new SongSuggestion("Weightless", "Marconi Union", "Scientifically proven to reduce anxiety"));
                songs.add(new SongSuggestion("Clair de Lune", "Debussy", "Timeless calm and beauty"));
                songs.add(new SongSuggestion("River Flows in You", "Yiruma", "Peaceful piano meditation"));
                break;
            case "tired":
                songs.add(new SongSuggestion("Eye of the Tiger", "Survivor", "Classic energy booster"));
                songs.add(new SongSuggestion("Stronger", "Kelly Clarkson", "Rebuild your inner strength"));
                songs.add(new SongSuggestion("Can't Stop the Feeling", "Justin Timberlake", "Uplifting rhythm"));
                break;
            case "stressed":
                songs.add(new SongSuggestion("Breathe Me", "Sia", "Emotional release"));
                songs.add(new SongSuggestion("The Sound of Silence", "Simon & Garfunkel", "Reflective calm"));
                songs.add(new SongSuggestion("Let It Be", "The Beatles", "Timeless comfort"));
                break;
            case "anxious":
                songs.add(new SongSuggestion("Breathin", "Ariana Grande", "About managing anxiety"));
                songs.add(new SongSuggestion("Fix You", "Coldplay", "Comforting embrace"));
                songs.add(new SongSuggestion("Ocean Eyes", "Billie Eilish", "Soothing vocals"));
                break;
            case "sad":
                songs.add(new SongSuggestion("Fight Song", "Rachel Platten", "Reminder of your strength"));
                songs.add(new SongSuggestion("Rise Up", "Andra Day", "Healing empowerment"));
                songs.add(new SongSuggestion("Brave", "Sara Bareilles", "Encourages self-expression"));
                break;
            case "angry":
                songs.add(new SongSuggestion("Roar", "Katy Perry", "Channel anger to empowerment"));
                songs.add(new SongSuggestion("Stronger", "Kanye West", "Turn frustration to fuel"));
                songs.add(new SongSuggestion("Shake It Off", "Taylor Swift", "Let it go"));
                break;
            default:
                songs.add(new SongSuggestion("Here Comes the Sun", "The Beatles", "Universal uplift"));
                songs.add(new SongSuggestion("Three Little Birds", "Bob Marley", "Everything's gonna be alright"));
                songs.add(new SongSuggestion("What a Wonderful World", "Louis Armstrong", "Perspective shift"));
        }
        return songs;
    }

    // ============ MOVIES ============
    private List<MovieSuggestion> getMovies(String mood) {
        List<MovieSuggestion> movies = new ArrayList<>();
        switch (mood) {
            case "happy":
                movies.add(new MovieSuggestion("La La Land", "Musical", "Joyful celebration of dreams"));
                movies.add(new MovieSuggestion("The Intern", "Comedy", "Heartwarming and light"));
                movies.add(new MovieSuggestion("Paddington 2", "Family", "Pure feel-good cinema"));
                break;
            case "calm":
                movies.add(new MovieSuggestion("My Neighbor Totoro", "Animation", "Gentle Studio Ghibli magic"));
                movies.add(new MovieSuggestion("Amélie", "Romance", "Whimsical and soothing"));
                movies.add(new MovieSuggestion("Julie & Julia", "Drama", "Cozy and inspiring"));
                break;
            case "tired":
                movies.add(new MovieSuggestion("The Secret Life of Walter Mitty", "Adventure", "Inspires action"));
                movies.add(new MovieSuggestion("Wild", "Drama", "Journey of self-discovery"));
                movies.add(new MovieSuggestion("Soul", "Animation", "Rediscover your spark"));
                break;
            case "stressed":
                movies.add(new MovieSuggestion("Eat Pray Love", "Drama", "Self-care journey"));
                movies.add(new MovieSuggestion("Chef", "Comedy", "Passion and joy"));
                movies.add(new MovieSuggestion("The Grand Budapest Hotel", "Comedy", "Visual escape"));
                break;
            case "anxious":
                movies.add(new MovieSuggestion("Inside Out", "Animation", "Understanding emotions"));
                movies.add(new MovieSuggestion("A Beautiful Mind", "Drama", "Managing mental challenges"));
                movies.add(new MovieSuggestion("Silver Linings Playbook", "Drama", "Hope and healing"));
                break;
            case "sad":
                movies.add(new MovieSuggestion("The Pursuit of Happyness", "Drama", "Resilience and hope"));
                movies.add(new MovieSuggestion("Hidden Figures", "Drama", "Empowering true story"));
                movies.add(new MovieSuggestion("Little Women", "Drama", "Sisterhood and warmth"));
                break;
            case "angry":
                movies.add(new MovieSuggestion("Wonder Woman", "Action", "Channel your power"));
                movies.add(new MovieSuggestion("Erin Brockovich", "Drama", "Righteous fury done right"));
                movies.add(new MovieSuggestion("Legally Blonde", "Comedy", "Turn anger into achievement"));
                break;
            default:
                movies.add(new MovieSuggestion("Forrest Gump", "Drama", "Timeless perspective"));
                movies.add(new MovieSuggestion("The Princess Diaries", "Comedy", "Feel-good classic"));
                movies.add(new MovieSuggestion("Coco", "Animation", "Beautiful and moving"));
        }
        return movies;
    }

    // ============ YOUTUBE VIDEOS ============
    private List<YoutubeSuggestion> getYoutubeVideos(String mood) {
        List<YoutubeSuggestion> videos = new ArrayList<>();
        switch (mood) {
            case "happy":
                videos.add(new YoutubeSuggestion("Morning Yoga for Happiness", "Yoga", "Amplify your positive energy"));
                videos.add(new YoutubeSuggestion("Gratitude Meditation 10 min", "Meditation", "Deepen appreciation"));
                videos.add(new YoutubeSuggestion("Dance Workout for PCOS", "Fitness", "Fun movement for hormones"));
                break;
            case "calm":
                videos.add(new YoutubeSuggestion("Yin Yoga for Deep Relaxation", "Yoga", "Maintain your peace"));
                videos.add(new YoutubeSuggestion("Sleep Meditation 20 min", "Meditation", "Prepare for deep rest"));
                videos.add(new YoutubeSuggestion("Nature Sounds Forest", "Ambient", "Extended tranquility"));
                break;
            case "tired":
                videos.add(new YoutubeSuggestion("Yoga for Thyroid Health", "Yoga", "Boost energy naturally"));
                videos.add(new YoutubeSuggestion("Energizing Morning Routine", "Fitness", "Wake up your body"));
                videos.add(new YoutubeSuggestion("Pranayama for Fatigue", "Breathing", "Ancient energy technique"));
                break;
            case "stressed":
                videos.add(new YoutubeSuggestion("Yoga for Stress Relief PCOS", "Yoga", "Lower cortisol levels"));
                videos.add(new YoutubeSuggestion("Guided Meditation for Stress", "Meditation", "Immediate calm"));
                videos.add(new YoutubeSuggestion("4-7-8 Breathing Tutorial", "Breathing", "Instant nervous system reset"));
                break;
            case "anxious":
                videos.add(new YoutubeSuggestion("Yoga for Anxiety 15 min", "Yoga", "Release tension"));
                videos.add(new YoutubeSuggestion("Anxiety Grounding Meditation", "Meditation", "Return to present"));
                videos.add(new YoutubeSuggestion("Box Breathing Guided", "Breathing", "Calm nervous system"));
                break;
            case "sad":
                videos.add(new YoutubeSuggestion("Heart Opening Yoga", "Yoga", "Release emotional blocks"));
                videos.add(new YoutubeSuggestion("Self-Compassion Meditation", "Meditation", "Gentle inner care"));
                videos.add(new YoutubeSuggestion("Healing Affirmations for Women", "Wellness", "Rebuild self-worth"));
                break;
            case "angry":
                videos.add(new YoutubeSuggestion("Power Yoga for Release", "Yoga", "Channel intense energy"));
                videos.add(new YoutubeSuggestion("Cooling Breath Sitali Pranayama", "Breathing", "Calm the fire"));
                videos.add(new YoutubeSuggestion("Kickboxing Cardio Workout", "Fitness", "Healthy anger release"));
                break;
            default:
                videos.add(new YoutubeSuggestion("Yoga for Hormonal Balance", "Yoga", "Support your body"));
                videos.add(new YoutubeSuggestion("10 Min Mindfulness Meditation", "Meditation", "Center yourself"));
                videos.add(new YoutubeSuggestion("Wellness Routine for Women", "Wellness", "Daily self-care"));
        }
        return videos;
    }
}
