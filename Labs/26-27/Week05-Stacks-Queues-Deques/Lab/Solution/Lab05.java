public class Lab05 {

    // ===================================================================
    // Problem 1: isBalanced
    // ===================================================================

    public static boolean isBalanced(String s, MyStack<Character> stack) {
        if (s == null) return false;
        for (int i = 0; i < s.length(); i++) {
            char ch = s.charAt(i);
            if (ch == '(' || ch == '[' || ch == '{') {
                stack.push(ch);
            } else if (ch == ')' || ch == ']' || ch == '}') {
                if (stack.isEmpty()) return false;          // kapatılacak açılış yok
                char open = stack.pop();
                if (!matches(open, ch)) return false;       // yanlış eşleşme
            }
            // diğer karakterler yok sayılır
        }
        return stack.isEmpty();                             // açık kalan parantez var mı?
    }

    private static boolean matches(char open, char close) {
        return (open == '(' && close == ')')
            || (open == '[' && close == ']')
            || (open == '{' && close == '}');
    }

    // ===================================================================
    // Problem 2: applyBackspaces
    // ===================================================================

    public static String applyBackspaces(String s, MyStack<Character> stack) {
        if (s == null) return null;
        for (int i = 0; i < s.length(); i++) {
            char ch = s.charAt(i);
            if (ch == '#') {
                if (!stack.isEmpty()) stack.pop();
            } else {
                stack.push(ch);
            }
        }
        // Stack'ten ters sırada çıkar; diziyi sondan başa doldurarak düzelt
        char[] result = new char[stack.size()];
        for (int i = result.length - 1; i >= 0; i--) {
            result[i] = stack.pop();
        }
        return new String(result);
    }

    // ===================================================================
    // Problem 3: evaluatePostfix
    // ===================================================================

    public static int evaluatePostfix(String expr, MyStack<Integer> stack) {
        String[] tokens = expr.split(" ");
        for (String t : tokens) {
            if (t.equals("+") || t.equals("-") || t.equals("*") || t.equals("/")) {
                int right = stack.pop();   // ilk çıkan sağ operand
                int left = stack.pop();
                int value;
                if (t.equals("+")) value = left + right;
                else if (t.equals("-")) value = left - right;
                else if (t.equals("*")) value = left * right;
                else value = left / right;
                stack.push(value);
            } else {
                stack.push(Integer.parseInt(t));
            }
        }
        return stack.pop();
    }

    // ===================================================================
    // Problem 4: roundRobin
    // ===================================================================

    public static int[] roundRobin(int[] times, int quantum, MyQueue<Integer> queue) {
        if (times == null || quantum < 1) return null;

        int[] remaining = new int[times.length];   // times'ın kopyası, orijinal değişmez
        for (int i = 0; i < times.length; i++) {
            remaining[i] = times[i];
            queue.enqueue(i);
        }

        int[] finished = new int[times.length];
        int count = 0;
        while (!queue.isEmpty()) {
            int job = queue.dequeue();
            remaining[job] -= Math.min(quantum, remaining[job]);
            if (remaining[job] > 0) {
                queue.enqueue(job);      // işi kaldı, sona geri
            } else {
                finished[count++] = job; // bitti
            }
        }
        return finished;
    }

    public static void main(String[] args) {
        System.out.println(isBalanced("{[()]}", new ArrayStack<>(10)));   // true
        System.out.println(isBalanced("([)]", new LinkedStack<>()));      // false
        System.out.println(applyBackspaces("xy#z##w", new ArrayStack<>(10))); // w
        System.out.println(evaluatePostfix("10 2 8 * + 3 -", new LinkedStack<>())); // 23
        System.out.println(evaluatePostfix("2 7 -", new ArrayStack<>(5)));          // -5
        int[] r = roundRobin(new int[]{0, 3, 0}, 1, new LinkedQueue<>());
        System.out.println(r[0] + " " + r[1] + " " + r[2]);               // 0 2 1
    }
}

// ===================================================================
// Provided interfaces. Do not modify.
// ===================================================================

interface MyList<E> {
    int size();
    boolean isEmpty();
}

interface MyStack<E> extends MyList<E> {
    boolean push(E e);
    E pop();
    E top();
}

interface MyQueue<E> extends MyList<E> {
    boolean enqueue(E e);
    E dequeue();
    E first();
}

// ===================================================================
// Part 1: Node
// ===================================================================

class Node<E> {
    E item;
    Node<E> next;

    Node(E item, Node<E> next) {
        this.item = item;
        this.next = next;
    }
}

// ===================================================================
// Part 2: ArrayStack
// ===================================================================

class ArrayStack<E> implements MyStack<E> {
    E[] data;
    int top;

    @SuppressWarnings("unchecked")
    ArrayStack(int capacity) {
        if (capacity < 1) capacity = 1;
        data = (E[]) new Object[capacity];
        top = -1;
    }

    public boolean push(E e) {
        if (isFull()) return false;
        data[++top] = e;
        return true;
    }

    public E pop() {
        if (isEmpty()) return null;
        E old = data[top];
        data[top] = null;
        top--;
        return old;
    }

    public E top() {
        if (isEmpty()) return null;
        return data[top];
    }

    public int size() { return top + 1; }

    public boolean isEmpty() { return top == -1; }

    public boolean isFull() { return top == data.length - 1; }

    public int capacity() { return data.length; }
}

// ===================================================================
// Part 3: LinkedStack (top = head, böylece push/pop O(1))
// ===================================================================

class LinkedStack<E> implements MyStack<E> {
    Node<E> head;
    int size;

    LinkedStack() {
        head = null;
        size = 0;
    }

    public boolean push(E e) {
        head = new Node<>(e, head);
        size++;
        return true;
    }

    public E pop() {
        if (head == null) return null;
        E old = head.item;
        head = head.next;
        size--;
        return old;
    }

    public E top() {
        if (head == null) return null;
        return head.item;
    }

    public int size() { return size; }

    public boolean isEmpty() { return size == 0; }
}

// ===================================================================
// Part 4: LinkedQueue (head = ön, tail = arka)
// ===================================================================

class LinkedQueue<E> implements MyQueue<E> {
    Node<E> head;
    Node<E> tail;
    int size;

    LinkedQueue() {
        head = null;
        tail = null;
        size = 0;
    }

    public boolean enqueue(E e) {
        Node<E> n = new Node<>(e, null);
        if (tail == null) head = n;   // boş kuyruk: hem ön hem arka
        else tail.next = n;
        tail = n;
        size++;
        return true;
    }

    public E dequeue() {
        if (head == null) return null;
        E old = head.item;
        head = head.next;
        if (head == null) tail = null;   // son eleman çıktı: tail de null olmalı
        size--;
        return old;
    }

    public E first() {
        if (head == null) return null;
        return head.item;
    }

    public int size() { return size; }

    public boolean isEmpty() { return size == 0; }
}
