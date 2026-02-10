//this file is to mimic a multi page application:
window.addEventListener('DOMContentLoaded', () => {
    
    
    function handleRoute(): void {
        const path = window.location.pathname;

        // Redirect root to /students
        if (path === "/" || path === "/index.html") {
            history.replaceState(null, "", "/students");
            handleRoute();
            return;
        }

        const studentsView = document.getElementById('studentsView') as HTMLElement;
        const ordersView = document.getElementById('ordersView') as HTMLElement;
        
        const btnStudents = document.getElementById('btnStudents') as HTMLButtonElement;
        const btnOrders = document.getElementById('btnOrders') as HTMLButtonElement;

        
        studentsView.style.display = 'none';
        ordersView.style.display = 'none';
        btnStudents.classList.remove('active');
        btnOrders.classList.remove('active');

        if (path === "/orders") {
            
            ordersView.style.display = 'block';
            btnOrders.classList.add('active');

           
            (document.getElementById('studentSearch') as HTMLInputElement).value = "";
            (document.getElementById('selectedStudentId') as HTMLInputElement).value = "";
            document.getElementById('autocompleteResults')!.innerHTML = "";
            document.getElementById('ordersList')!.innerHTML = "Select a student to view orders.";
            (document.getElementById('addOrderForm') as HTMLFormElement).reset();
            document.getElementById('orderFormMsg')!.textContent = "";
            document.getElementById('ordersHeader')!.textContent = ""; 
            
        } else {
            
            studentsView.style.display = 'block';
            btnStudents.classList.add('active');
            
            (document.getElementById('addStudentForm') as HTMLFormElement).reset();
            document.getElementById('studentFormMsg')!.textContent = "";
        }
    }

    document.getElementById('btnStudents')!.addEventListener('click', () => {
        history.pushState(null, "", "/students");
        handleRoute();
    });

    document.getElementById('btnOrders')!.addEventListener('click', () => {
        history.pushState(null, "", "/orders");
        handleRoute();
    });

    window.addEventListener('popstate', handleRoute);

    handleRoute();
});