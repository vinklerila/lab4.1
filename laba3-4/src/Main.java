import characters.ProfZvezdochkin;
import characters.Scientist;
import characters.Znayka;
import discussion.Discussion;
import enums.AccuracyLevel;
import enums.Mood;
import exceptions.InvalidDiscussionStateException;
import exceptions.NoQuorumException;
import objects.Book;
import objects.Invitation;
import org.Academy;

import java.util.Random;

public class Main {
    public static void main(String[] args) {
        // Вариативность: можно менять эти стартовые параметры
        AccuracyLevel accuracy = (new Random().nextBoolean()) ? AccuracyLevel.HIGH : AccuracyLevel.LOW;

        int quorum = 4;         // сколько нужно
        int membersCount = 5;   // сколько пришло (поставь 2, чтобы увидеть перенос)

        System.out.println("=== СТАРТ СЦЕНАРИЯ ===");
        System.out.println("Научность книги: " + accuracy);
        System.out.println("Кворум требуется: " + quorum + ", пришло: " + membersCount);
        System.out.println();

        Znayka znayka = new Znayka("Знайка", Mood.CALM, 7, 5);
        ProfZvezdochkin prof = new ProfZvezdochkin("Профессор Звёздочкин", Mood.CALM, 9);

        Academy academy = new Academy("Академия астрономических наук", quorum);

        // Добавляем учёных (случайный “вкус к фантазии”)
        Random rnd = new Random();
        for (int i = 1; i <= membersCount; i++) {
            int taste = rnd.nextInt(101); // 0..100
            academy.addMember(new Scientist("Учёный-" + i, Mood.CALM, taste));
        }

        // 1) Распространение книги
        Book book = znayka.writeBook("Книжка Знайки", accuracy);
        System.out.println("Книга наделала много шума. Коротышки читают её...");
        System.out.println();

        // Учёные читают
        for (Scientist s : academy.getMembers().stream()
                .filter(m -> m instanceof Scientist)
                .map(m -> (Scientist) m)
                .toList()) {

            s.read(book); // внутри reactTo
            if (s.getMood() == Mood.PLEASED) {
                book.increasePopularity(2);
            }
        }

        System.out.println();
        System.out.println("=== Реакция профессора ===");
        prof.read(book); // critique внутри reactTo

        System.out.println();
        System.out.println("=== Предложение обсудить книгу ===");
        prof.proposeDiscussion(academy, book);

        System.out.println();
        System.out.println("=== Приглашение ===");
        Invitation invitation = academy.sendInvitationTo(znayka, book);
        znayka.arrive(invitation);

        System.out.println();
        System.out.println("=== Обсуждение в академии ===");

        try {
            Discussion discussion = academy.holdEvent(book, prof);

            System.out.println();
            System.out.println("=== Защита Знайки ===");
            znayka.defend(book, discussion);

            System.out.println();
            System.out.println("Итог: " + book);
            System.out.println("Итог: " + znayka);

        } catch (NoQuorumException e) {
            System.out.println(e.getMessage());
            System.out.println("Обсуждение перенесли из-за нехватки людей.");
        } catch (InvalidDiscussionStateException e) {
            System.out.println(e.getMessage());
            System.out.println("Сценарий прерван из-за ошибки состояния обсуждения.");
        }

        System.out.println();
        System.out.println("=== КОНЕЦ СЦЕНАРИЯ ===");
    }
}
