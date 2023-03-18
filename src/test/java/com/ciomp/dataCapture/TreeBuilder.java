package com.ciomp.dataCapture;

/**
 * Build a binary tree from a generalized list. input is like
 * this:A(B(D,E(G,)),C(,F))#
 */
public class TreeBuilder {

	private static class Node {
		char value;
		Node left;
		Node right;
	}

	/**
	 * Build a binary tree from a generalized list.
	 * 
	 * @param glist glist is a generalized list, for example: A(B(D,E(G,)),C(,F))#
	 * @return the root node of tree
	 */
	public static Node creatTree(String glist) {
		if (glist.isEmpty()) {
			return null;
		}
		Node[] stack = new Node[glist.length()];
		int pos = 0;
		int top = -1;
		Node root = new Node();
		if ((glist.charAt(pos) + "").matches("[A-Z]")) { // if is upper character, push in stack
			root.value = glist.charAt(pos);
			stack[++top] = root;
		} else {
			return null;
		}
		while (glist.charAt(pos) != '#') {
			char ch = glist.charAt(pos);
			if (ch == '(') {
				pos++;
				if ((glist.charAt(pos) + "").matches("[A-Z]")) {
					Node tmp = new Node();
					tmp.value = glist.charAt(pos);
					stack[top].left = tmp;
					if (glist.charAt(pos + 1) == '(') { // if has sub-tree, push in stack
						stack[++top] = tmp;
					}
					pos++;
				} else if (glist.charAt(pos) == ',') {
					stack[top].left = null;
				}
			} else if (glist.charAt(pos) == ',') { // after ',' is right sub-tree.
				pos++;
				if ((glist.charAt(pos) + "").matches("[A-Z]")) {
					Node tmp = new Node();
					tmp.value = glist.charAt(pos);
					stack[top--].right = tmp; // pop stack
					if (glist.charAt(pos + 1) == '(') { // if has sub-tree, push in stack
						stack[++top] = tmp;
					}
					pos++;
				} else {
					stack[top--].right = null;
				}
			} else {
				pos++;
			}
		}
		if (top == -1) { // test whether the result is true.
			System.out.println(true);
		}
		return root;
	}

	/**
	 * Build a binary tree from a generalized list. version 2, use switch grammar
	 * 
	 * @param glist glist is a generalized list, for example: A(B(D,E(G,)),C(,F))#
	 * @return the root node of tree
	 */
	public static Node creatTree2(String glist) {
		if (glist.isEmpty()) {
			return null;
		}
		Node[] stack = new Node[glist.length()];
		int top = -1;
		int flag = 0; // right sub-tree or left sub-tree
		int pos = 0; // char position
		Node root = null;
		Node tmp = null;
		while (glist.charAt(pos) != '#') {
			char ch = glist.charAt(pos);
			switch (ch) {
			case '(':
				stack[++top] = tmp;// push in
				pos++;
				flag = 1; // left sub-tree
				break;
			case ',':
				pos++;
				flag = 2; // right sub-tree
				break;
			case ')':
				pos++;
				top--; // pop out
				break;
			default:
				tmp = new Node();
				tmp.value = ch;
				if (root == null) { // link the root
					root = tmp;
				}
				if (flag == 1) {
					stack[top].left = tmp;
				} else if (flag == 2) {
					stack[top].right = tmp;
				}
				pos++;
			}
		}
		return root;
	}

	public static void printPreTree(Node root) {
		if (root != null) {
			System.out.print(root.value + " ");
			printPreTree(root.left);
			printPreTree(root.right);
		}
	}

	/**
	 * the non-recursion pre traversal of tree
	 * 
	 * @param root
	 */
	public static void printPreTreeNonRecursion(Node root) {
		Node tmp = root;
		Node[] stack = new Node[20];
		int top = -1;
		while (tmp != null || top != -1) {
			if (tmp != null) {
				System.out.printf(tmp.value + " ");
				if (tmp.right != null) {
					stack[++top] = tmp.right;
				}
				tmp = tmp.left;
			} else {
				tmp = stack[top--];
			}
		}
		System.out.println();
	}

	/**
	 * the hierarchical traversal of tree
	 * 
	 * @param root
	 */
	public static void printHierarchical(Node root) {
		Node[] queen = new Node[20];
		int head = 0;
		int tail = 0;
		Node tmp = root;
		queen[tail++ % 20] = tmp;
		while (tail != head) {
			tmp = queen[head++ % 20];
			System.out.printf(tmp.value + " ");
			if (tmp.left != null) {
				queen[tail++ % 20] = tmp.left;
			}
			if (tmp.right != null) {
				queen[tail++ % 20] = tmp.right;
			}
		}
		System.out.println();
	}

	/**
	 * 树的中序非递归遍历 the middle non-recursion traversal of tree
	 * 
	 * @param root
	 */
	public static void printMidTreeNonRecursion(Node root) {
		Node[] stack = new Node[20];
		int top = -1;
		Node tmp = root;
		while (tmp != null || top != -1) {
			while (tmp != null) {
				stack[++top] = tmp;
				tmp = tmp.left;
			}
			if (top != -1) {
				tmp = stack[top--];
				System.out.printf(tmp.value + " ");
				tmp = tmp.right;
			}
		}
		System.out.println();
	}

	/**
	 * 树的中序递归遍历 the middle recursion traversal of tree
	 * 
	 * @param root
	 */
	public static void printMidTree(Node root) {
		if (root != null) {
			printMidTree(root.left);
			System.out.printf(root.value + " ");
			printMidTree(root.right);
		}
	}

	/**
	 * 树的后序递归遍历 the suffix recursion of traversal of tree
	 */
	public static void printSufTree(Node root) {
		if (root != null) {
			printSufTree(root.left);
			printSufTree(root.right);
			System.out.printf(root.value + " ");
		}
	}

	/**
	 * the suffix non-recursion traversal of tree
	 */
	public static void printSufTreeNonRecursion(Node root) {
		class FlagNode {
			Node node;
			int flag;
		}
		FlagNode[] stack = new FlagNode[20];
		int top = -1;
		Node tmp = root;
		while (top != -1 || tmp != null) {
			while (tmp != null) {
				FlagNode flagNode = new FlagNode();
				flagNode.node = tmp;
				flagNode.flag = 0;
				stack[++top] = flagNode;
				tmp = tmp.left;
			}
			if (top != -1) {
				if (stack[top].flag == 0) {
					stack[top].flag = 1;
					tmp = stack[top].node.right;
				} else {
					System.out.printf(stack[top--].node.value + " ");
				}
			}
		}
		System.out.println();
	}

	/**
	 * 以广义表的形式把树打印出来
	 * 
	 * @param root
	 */
	public static void printGTree(Node root) {
		if (root != null) {
			System.out.printf(root.value + "");
			if (root.left != null || root.right != null) {
				System.out.printf("(");
				printGTree(root.left);
				System.out.printf(",");
				printGTree(root.right);
				System.out.printf(")");
			}
		}
	}

	public static void main(String[] args) {
		// write your code here
		Node root = creatTree("A(B(G,H(K,L)),C(D,E(F,)))#");
		System.out.println("Pre traversal: ");
		printPreTree(root);
		System.out.println();
		printPreTreeNonRecursion(root);

		System.out.println(" : ");
		printHierarchical(root);

		Node root2 = creatTree2("A(B(G(H(K(,J(,Z)),),I),M(,N)),C(D,E(F,)))#");
		System.out.println("Mid traversal: ");
		printMidTree(root2);
		System.out.println();
		printMidTreeNonRecursion(root2);
		System.out.println("Suf traversal: ");
		printSufTree(root2);
		System.out.println();
		printSufTreeNonRecursion(root2);
	}
}