public interface Protocol {
    String processInput(String input);
    boolean shouldClose();
}
