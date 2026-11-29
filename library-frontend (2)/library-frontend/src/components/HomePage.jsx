import React, { useEffect, useState } from 'react'
import CourseTable from './CourseTable'
function HomePage() {

    const book = "Full Stack web Technology";

    const gender = 'F';

    const books = [
        {   
            code:"Web001",
            name:"Full stack web technology",
            author:"Shema",
            price: 100
        },
        {
            code: "SOD001",
            name: "Mastering Software engineering",
            author:'Ines',
            price: 150
        },
        {
            code: "SOD001",
            name: "Foundation of Finance",
            author:'Eric',
            price: 190
        }
    ]
    const coursesFromBackend = [
        {   
            code:"INSY001",
            name:"WebTechnology",
            hour:"18:00 - 21:00",
            group:"A"
            
        },
        {
            code: "SOD001",
            name: "Software engineering",
            hour:'14:00 - 17:00',
            group:"B"
            
        },
        {
            code: "SOD001",
            name: "Java programming",
            hour:'8:30 - 11:30',
            group:"C"
            
        }
    ]
   function CourseForThisSemester(){
        const [Courses, setCourses] = useState([])

        useEffect(() =>{
            setCourses(coursesFromBackend)
        }, [])
    }
    
  return (
    <div>
        <div><h2>This is the home page</h2></div>
        <div><p>These are the available books :<br/></p></div>
          <div>{
          gender === 'F' ? <div>hello Girl</div> :<div>hello Boy</div> 
        }</div>
        <div>
            <ol>
            {
                books.map(book => <li key={book.code}>{book.name}</li>)
            } 
            </ol>
        </div>
        <div>
            <p>Total Price of  {books.length} books is {books.reduce((total, book) => total + book.price, 0)}</p>
        </div>
        <div>
           <h2>Available Courses</h2>
           <CourseTable courses={coursesFromBackend}/>
        </div>
    </div>
  )
}

export default HomePage