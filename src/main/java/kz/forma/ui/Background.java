package kz.forma.ui;

import kz.forma.service.CatalogChangedException;
import javax.swing.*;
import java.awt.Component;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;

final class Background {
    private Background() {}

    // Только запрос работает в фоне. Обновление окна всегда выполняется в потоке Swing.
    static <T> void run(Component parent, Callable<T> query, Consumer<T> success,
                        Runnable finished, Runnable onConflict) {
        new SwingWorker<T, Void>() {
            protected T doInBackground() throws Exception {
                return query.call();
            }

            protected void done() {
                try {
                    success.accept(get());
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException e) {
                    Throwable cause = e.getCause();
                    if (cause instanceof CatalogChangedException) {
                        onConflict.run();
                        Ui.warning(parent, cause.getMessage());
                    } else if (cause instanceof IllegalArgumentException) {
                        Ui.warning(parent, cause.getMessage());
                    } else {
                        cause.printStackTrace();
                        Ui.warning(parent, "Не удалось выполнить запрос. Проверьте подключение к PostgreSQL и повторите попытку.");
                    }
                } finally {
                    finished.run();
                }
            }
        }.execute();
    }

    static <T> void run(Component parent, Callable<T> query, Consumer<T> success, Runnable finished) {
        run(parent, query, success, finished, () -> {});
    }
}
