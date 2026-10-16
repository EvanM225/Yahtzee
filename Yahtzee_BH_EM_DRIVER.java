/*
3/5/24
The program will use GUIs to display the game of Yahtzee. After gathering user information for amount of players and
their names, it will create a YahtzeePlayers class for each one. Using the GUIs with the class allows for the
scorecard to be updated as the user gets a score for a category. The GUIs also allow for the dice to be re-rolled
and update the dice to accuratly display the change.*/
import java.util.ArrayList;
import static javax.swing.JOptionPane.*;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import javax.swing.JScrollPane;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.BorderLayout;
import javax.swing.JButton;
import javax.swing.ImageIcon;
import javax.swing.JCheckBox;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.JDialog;
import java.awt.Dialog;

public class Yahtzee_BH_EM_DRIVER{
	//Declaring Variables to be used everywhere for easier use and allowing for proper display of the GUIs
	//used to update the images/checkBoxes in event player uses all their rolls so they are forced to choose a category to score
	static JPanel imagePanel = new JPanel();
	static JPanel checkBoxPanel = new JPanel();
	//Allows for the scoreCard to be updated easier instead of recreating it with each call to display it
	static JFrame scoreCardFrame;
    static JTable scoreTable;
	static ArrayList<YahtzeePlayers> players = new ArrayList<>();

	public static void main(String[] args)throws InterruptedException{
		//Declaring Variables
		String[] categories = {"Categories", "Ones", "Twos", "Threes", "Fours", "Fives", "Sixes", "Upper Score", "Upper Bonus (35)",
		"Three of a kind", "Four of a kind", "Full House (25)", "Small Straight (30)", "Large Straight (40)", "Yahtzee (50)",
		"Chance", "Lower Total", "Total"};
		//Creating an imageIcon to show the rules as an image using a MessageDialog
		ImageIcon imageIcon = new ImageIcon("rules.png");
		String winner = " ", highestNum = "0";
		int roundNum = 1, maxNum = categories.length-1;
		final int NUMROLLS = 3;
		final int MAXROUNDS = 13;
		boolean isTie = false;

		//Setting the checkBoxes and images to be in a FlowLayout pattern so they can be nicely displayed
		checkBoxPanel.setLayout(new FlowLayout());
		imagePanel.setLayout(new FlowLayout());

		//Displaying the rules to the plater by displaying an image
		showMessageDialog(null, imageIcon, "Yahtzee Rules", PLAIN_MESSAGE);

		//shows a dialog box asking the user for how many players they want and validating it
		int numPlayers = validation(Integer.parseInt(showInputDialog("How many players do you want? (1-4) ")));

		//for loop -- getting the names of all players and creating a new class to add to the players ArrayList
		for (int i = 0; i < numPlayers; i++){
			//shows a dialog box asking the user for the names of each player and validating it
			players.add(i, new YahtzeePlayers(validation(showInputDialog("What is the name of player " +
			(i+1) + "?")), categories, NUMROLLS));
		}

		//displaying the table using JTable and other
		createTable(categories);

		//for loops -- running the enitre Yahtzee game -- going through each players turn for the 13 rounds and getting their choices
		//and scores set up properly using the showGUI
		for (int i = 0; i < MAXROUNDS; i++){
			for (int j = 0; j < numPlayers; j++){
				//Displaying a message to show the user whos turn it now is to make it clear when the game shows up next
				showMessageDialog(null, players.get(j).getName() + "'s Turn", "New Turn!", DEFAULT_OPTION);
				//if statement -- going to the GUI if the player chooses to reRoll or if no choice has been entered.
				//This is reset afterwards.
				if (players.get(j).getChoice() == 14 || players.get(j).getChoice() == -1){
					players.get(j).diceRoll();
					showGUI(j);
				}
				players.get(j).setChoice(-1);
				players.get(j).resetDice();
				createTable(categories);
			}
			roundNum++;
			//If statement -- accurately displaying the rouds without having it display when the winner is being displayed
			if (roundNum != MAXROUNDS+1){
				//displaying a message showing the user a new round has begun
				showMessageDialog(null, "Beginning round " + roundNum, "New Round!", DEFAULT_OPTION);
			}

		}
		//for loops -- finding out who the winner of the game was by getting the max total score.
		for (int x = 0; x < players.size(); x++){
			//if else if statement -- finding the player who has the max totalScore
			//Also finding a tie between all players if there is one
			if (players.get(x).getScores(maxNum).compareTo(highestNum) > 0){
				highestNum = players.get(x).getScores(maxNum);
				winner = players.get(x).getName();
			}else if (players.get(x).getScores(maxNum).compareTo(highestNum) == 0 && !isTie){
				winner = "";
				highestNum = players.get(x).getScores(maxNum);
				isTie = true;
				//for loop -- going through all players to see how many have a tie.
				for (int k = 0; k < players.size(); k++){
					//if statement adding the names of all people who tie.
					if (players.get(k).getScores(maxNum).compareTo(highestNum) == 0)
						winner += players.get(k).getName() + " ";
				}
			}
		}

	//Adding a 500ms delay so that the winner is not missed since it can be easy to accidentally skip the dialog
	//Also to seperate it from appearing as another start to the round
	Thread.sleep(500);

	//if statement -- displaying a message of either the winner and their score or a tie and their score.
	if (!isTie)
		showMessageDialog(null, "The winner is " + winner + " with a score of " + highestNum, "WINNER", DEFAULT_OPTION);
	else
		showMessageDialog(null, "There was a tie between " + winner + " with all having a score of " + highestNum, "TIE", DEFAULT_OPTION);
	//used to close the program once the user clicks off the winner message
	System.exit(0);
	}
	/*The emthod will update the images from the showGUI method by recreating them and then using revalidate and repaint to display
	these changes. This also adds the functionality to the checkboxes for when the dice are re-rolled
	@Param j -- current players turn
	@Param remove -- boolean used to see if the JCheckBox needs to be removed or not. Removed when no rerolls left due to no need for it*/
	public static void updateImage(int j, boolean remove){
		//Declaring Variables
		boolean[] checkboxStates = new boolean[5];
		//Removing all the images to basically reset the imagePanel but used to keep the same frame open
		//Setting the flowLayout to be a FlowLayout to ensure it has the images.checkboxes displayed in the same row
		checkBoxPanel.removeAll();
		imagePanel.removeAll();
		//imagePanel.setLayout(new GridLayout(2, 3));
		//For loop -- Creating an image for each of the 5 dice corresponding to which dice is given.
		//Also creating a checkBox next to each one
		//These are added to a label to be added to the mainPanel later
		for (int i = 0; i < 5; i++){
			//Used to avoid an error for not being final/effectively final
			int[] iVal = {i};
			//Creating a blank image to add the correct image to it for the corresponding dice value
			ImageIcon image;
			//if else if statement -- creating a new ImageIcon based on what the current dice value is
			if (players.get(j).getSetDice(i) == 1){
				image = new ImageIcon("One.png");
			}else if (players.get(j).getSetDice(i) == 2){
				image = new ImageIcon("Two.png");
			}else if (players.get(j).getSetDice(i) == 3){
				image = new ImageIcon("Three.png");
			}else if (players.get(j).getSetDice(i) == 4){
				image = new ImageIcon("Four.png");
			}else if (players.get(j).getSetDice(i) == 5){
				image = new ImageIcon("Five.png");
			}else
				image = new ImageIcon("Six.png");

			//if statement -- determining if the JCheckBoxes should be added or not
			if (!remove){
				JCheckBox checkBox = new JCheckBox();
				checkBox.setSelected(checkboxStates[i]); // Set the checkbox state
				//Creating a ActionListener to determine what the user is doing with the checkbox.
				//When the check appears the value is set to true, otherwise it is false
				checkBox.addActionListener(new ActionListener() {
					@Override
					public void actionPerformed(ActionEvent e) {
						// Update the checkbox state when clicked
						checkboxStates[iVal[0]] = checkBox.isSelected();
					}
			   });
			   //Setting the boolean array inside the class to be what is needed to be rerolled/not
			   players.get(j).setReRoll(checkboxStates);
			   //adding the check to the image to make it appear to the left of it (since added first)
			   checkBoxPanel.add(checkBox);
			}

			//creatimg a JLabel to house the image so that it can be added to the imagePanel then adding to the imagePanel
			JLabel imageLabel = new JLabel(image);
			imagePanel.add(imageLabel);
		}
		//This allows for the images to be updated onto the dice GUI
		imagePanel.revalidate();
		imagePanel.repaint();

	}/*The method is used to show the main GUI where the dice can be rolled, selected to be kept the same, rerolling the dices,
	and choosing the choice of where to add the dice scores to.
	@Param j -- current player*/
	public static void showGUI(int j){
		//Using a JDialog so that the program does not continue without what is needed.
		//This allows for no continue option or anything to have to be added to stop the program instead.
		JDialog dice = new JDialog();
		//Created using an array to avoid an error
		boolean[] removeCheck = {false};
		String[] categoryOptions = {"Options","Ones", "Twos", "Threes", "Fours", "Fives", "Sixes", "Three of a kind", "Four of a kind",
		"Full House", "Small Straight", "Large Straight", "Yahtzee", "Chance", "re-roll dice"};
		//Creates the main JFrame that will display the rolling GUI and the associated options
		dice.setTitle(players.get(j).getName() + "'s Turn");
		//setting the JDialog to be disposed on close and creating a JPanel with a borderlayout to order the buttons
		dice.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
		JPanel mainPanel = new JPanel(new BorderLayout());

		//updates the images to display the starting roll
		updateImage(j, removeCheck[0]);

		//Creating a new Panel to display the button option seperated by the upper/lower totals
		//2,7 represents 2 rows and 7 columns where it is automatically adjusted with each remaining button
		JPanel choices = new JPanel(new GridLayout(2, 7));
		//declared as an array to avoid an error
		int[] reRoll = {0};
		//for loop -- going through the options and displaying them onto the GUI
		for (int i = 1; i < categoryOptions.length; i++){
			//if statement -- skipping the button creation if the category has already been filled out
			//and making sure to always display i at 14 since it is not included as a normal category/option in the class
			if (players.get(j).getUsedOptions(i) == false || i == 14){
				//Creating a new button with the name of the current category
				JButton button = new JButton(categoryOptions[i]);
				//used to set the choice later without it causing an error
				int iVal = i;
				//used to determine which button the user clicks and do what is needed based off that choice
				button.addActionListener(new ActionListener() {
					@Override
					public void actionPerformed(ActionEvent e) {
						// Action to perform when a bottom panel button is clicked
						int choice = iVal;
						//if else statement -- when choice is not 14 it will update the choice and score in the class then close the JDialog
						//otherwise it will re-roll the dice and add to reRoll
						if (choice != 14){
							players.get(j).setChoice(choice);
							players.get(j).addToScore();
							dice.dispose();
						}else{
							players.get(j).diceRoll();
							reRoll[0]++;

							//if statement -- removing the re-roll button whenever the max number of re-rolls is reached
							if (reRoll[0] == 2){
								choices.remove(button);
								//Allows for the button to be removed from the choices JPanel without needing to close it
								choices.revalidate();
								choices.repaint();
								removeCheck[0] = true;
							}
							//Updates the image to show the re-roll
							updateImage(j, removeCheck[0]);
						}
					}
				});
				//adding the button to the choices to display the buttons
				choices.add(button);
			}
		}

		//Adding the panels into the main panel to add to the main JFrame to display all the seperate components
		mainPanel.add(checkBoxPanel, BorderLayout.NORTH);
		mainPanel.add(imagePanel);
		mainPanel.add(choices, BorderLayout.SOUTH);

		//adding mainPanel to dice
		dice.add(mainPanel);
		//stops the user from being able to interact with anything but the dice GUI and allows the program to stop
		//running until this closes
		dice.setModalityType(Dialog.ModalityType.APPLICATION_MODAL);
		//Makes it so the JFrame does not appear as only minimize, fullscreen, and close options.
		//also puts it at the center then makes it visible
		dice.pack();
		//Used to set the location of the GUI to be under the scorecard and can be moved by the user (unlike the scorecard)
		dice.setLocation(0,325);
		//dice.setLocationRelativeTo(null);
		dice.setVisible(true);
	}
	/*The method makes sure the user entered 1-4 players
	@Param num -- user inputted number
	@Return num -- new user inputted number*/
	public static int validation(int num){
		while (num < 1 || num > 4){
			num = Integer.parseInt(showInputDialog("Enter a valid number (1-4) "));
		}
		return num;

	}
	/*The method validates that something is entered in for the name.
	@Param input -- user input
	@return input -- new user input*/
	public static String validation(String input){
		while (input.isEmpty() || input.trim().isEmpty()){
			//displays a dialog box asking the user to enter something if what they have is nothing previously
			input = showInputDialog("Enter something for the name");
		}
		return input;

	}

	/*The method will create the table that is used to display the scorecard. It is created in a way where
	it is updated as the games goes on without needing to close the window
	@Param categories -- used to display all the categories in Yahtzee*/
	public static void createTable(String[] categories) {
		//Creating the table used to display the categories and values
		DefaultTableModel model = new DefaultTableModel() {
			//used to make it so the user cannot edit the table
		    @Override
		    public boolean isCellEditable(int row, int column) {
				//Override isCellEditable to make all cells non-editable so the user cannot change the info in it
				return false;
		   }
		};
		//adding the categories to the table ad a header
		model.addColumn("Categories");

		//for loop -- adding the players to the table as a header as well as categories
		for (YahtzeePlayers player : players) {
		   model.addColumn(player.getName());
		}

		//for loop -- going through each of the categories and scores and displaying the scores
		//of each player as long as it is not set to its default value
		for (int i = 1; i < categories.length; i++) {
			//Used to make it easier to find the values of the scores and accurately display them in the table
		    Object[] row = new Object[players.size() + 1];
		    row[0] = categories[i];

			//for loop -- getting the scores and if a category has been used for a player
			//Depending on the conditions it will either display the score or a space
		    for (int j = 0; j < players.size(); j++) {
				String score = players.get(j).getScores(i);
				boolean used = players.get(j).getUsedTotal(i);

				//if statement -- displaying either the correct score or a space for the table containing the scores of all players
				if (i == 0 || !score.equals("0") || used) {
					row[j + 1] = score;
				} else {
					row[j + 1] = "";
				}
			}
			//adding the row to the model as it will get reset with each i interation
			model.addRow(row);
		}

		//Creating the JTable with the values from model
		scoreTable = new JTable(model);

		//Creating a JScrollPane from scoreTable to update into scoreCardFrame
		JScrollPane scrollPane = new JScrollPane(scoreTable);

		//if statement -- creating the scoreCardFrame if there is not already one
		//Otherwise the content is added to
		if (scoreCardFrame == null) {
			//Creating the JFrame and setting it to close on exit
			scoreCardFrame = new JFrame("Scorecard");
			scoreCardFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
			//Used to set the size of the frame and is adjusted by the amount of players to keep some consistency
			scoreCardFrame.setSize(200 + (100*players.size()), 400);
			//sets the location of the frame to be in the leftmost corner
			scoreCardFrame.setLocation(0,0);
			//adds the table to the frame after all changes made
			scoreCardFrame.getContentPane().add(scrollPane);
			// Set the frame to be visible
			scoreCardFrame.setVisible(true);
		} else {
			//Updates the content of the frame once it has already been created so it does not close out
			//this allows it to remain in the same place without needing to constanly close/reopen it to update
			scoreCardFrame.getContentPane().removeAll();
			scoreCardFrame.getContentPane().add(scrollPane);
			//allows for the content to be updated after re-adding the values so the frame is not closed
			scoreCardFrame.revalidate();
			scoreCardFrame.repaint();
		}
    }
}